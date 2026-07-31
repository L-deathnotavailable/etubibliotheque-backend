package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.exception.ResourceNotFoundException;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentDtoMapper studentDtoMapper;

    @Transactional
    public StudentResponseDTO create(StudentRequestDTO request) {
        ensureEmailAvailable(request.getEmail(), null);
        Student savedStudent = studentRepository.save(studentDtoMapper.toEntity(request));
        return studentDtoMapper.toResponseDTO(savedStudent);
    }

    public List<StudentResponseDTO> findAll() {
        return studentDtoMapper.toResponseDTOs(studentRepository.findAll());
    }

    public StudentResponseDTO findById(Long id) {
        return studentDtoMapper.toResponseDTO(findEntityById(id));
    }

    @Transactional
    public StudentResponseDTO update(Long id, StudentRequestDTO request) {
        Student student = findEntityById(id);
        ensureEmailAvailable(request.getEmail(), id);
        studentDtoMapper.updateEntity(request, student);
        return studentDtoMapper.toResponseDTO(studentRepository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        Student student = findEntityById(id);
        studentRepository.delete(student);
    }

    private Student findEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student with id " + id + " not found"));
    }

    private void ensureEmailAvailable(String email, Long currentStudentId) {
        boolean emailExists = currentStudentId == null
                ? studentRepository.existsByEmailIgnoreCase(email)
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(email, currentStudentId);

        if (emailExists) {
            throw new IllegalArgumentException("Student with email " + email + " already exists");
        }
    }
}
