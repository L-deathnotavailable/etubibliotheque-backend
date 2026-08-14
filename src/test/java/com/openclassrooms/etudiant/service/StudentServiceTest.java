package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.exception.ResourceNotFoundException;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentDtoMapper studentDtoMapper;
    @InjectMocks
    private StudentService studentService;

    @Test
    void createReturnsCreatedStudent() {
        // Vérifie la création et la conversion de l'étudiant enregistré en DTO.
        StudentRequestDTO request = request("jane.doe@example.com");
        Student student = student(1L, request.getEmail());
        StudentResponseDTO response = response(1L, request.getEmail());
        when(studentDtoMapper.toEntity(request)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(student);
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        StudentResponseDTO result = studentService.create(request);

        assertThat(result).isEqualTo(response);
        verify(studentRepository).save(student);
    }

    @Test
    void createRejectsDuplicateEmail() {
        // Vérifie qu'une adresse déjà utilisée n'est pas acceptée à la création.
        StudentRequestDTO request = request("jane.doe@example.com");
        when(studentRepository.existsByEmailIgnoreCase(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> studentService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void findAllReturnsMappedStudents() {
        // Vérifie que la liste issue du repository est convertie en DTO.
        List<Student> students = List.of(student(1L, "jane.doe@example.com"));
        List<StudentResponseDTO> responses = List.of(response(1L, "jane.doe@example.com"));
        when(studentRepository.findAll()).thenReturn(students);
        when(studentDtoMapper.toResponseDTOs(students)).thenReturn(responses);

        assertThat(studentService.findAll()).isEqualTo(responses);
    }

    @Test
    void findByIdRejectsUnknownStudent() {
        // Vérifie le résultat lorsque l'identifiant demandé n'existe pas.
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findByIdReturnsMappedStudent() {
        // Vérifie la consultation d'un étudiant existant.
        Student student = student(1L, "jane.doe@example.com");
        StudentResponseDTO response = response(1L, student.getEmail());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        StudentResponseDTO result = studentService.findById(1L);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void updateChangesAndReturnsStudent() {
        // Vérifie la modification d'un étudiant avec une adresse disponible.
        StudentRequestDTO request = request("new.email@example.com");
        Student student = student(1L, "old.email@example.com");
        StudentResponseDTO response = response(1L, request.getEmail());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentDtoMapper.toResponseDTO(student)).thenReturn(response);

        StudentResponseDTO result = studentService.update(1L, request);

        assertThat(result).isEqualTo(response);
        verify(studentDtoMapper).updateEntity(request, student);
        verify(studentRepository).save(student);
    }

    @Test
    void deleteRemovesExistingStudent() {
        // Vérifie la suppression d'un étudiant existant.
        Student student = student(1L, "jane.doe@example.com");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.delete(1L);

        verify(studentRepository).delete(student);
    }

    private StudentRequestDTO request(String email) {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setEmail(email);
        request.setBirthDate(LocalDate.of(2000, 1, 1));
        return request;
    }

    private Student student(Long id, String email) {
        Student student = new Student();
        student.setId(id);
        student.setFirstName("Jane");
        student.setLastName("Doe");
        student.setEmail(email);
        student.setBirthDate(LocalDate.of(2000, 1, 1));
        return student;
    }

    private StudentResponseDTO response(Long id, String email) {
        StudentResponseDTO response = new StudentResponseDTO();
        response.setId(id);
        response.setFirstName("Jane");
        response.setLastName("Doe");
        response.setEmail(email);
        response.setBirthDate(LocalDate.of(2000, 1, 1));
        return response;
    }
}
