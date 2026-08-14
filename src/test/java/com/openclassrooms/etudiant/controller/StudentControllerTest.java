package com.openclassrooms.etudiant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.etudiant.dto.LoginRequestDTO;
import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.repository.StudentRepository;
import com.openclassrooms.etudiant.repository.UserRepository;
import com.openclassrooms.etudiant.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:student-test;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.docker.compose.enabled=false"
})
@AutoConfigureMockMvc
class StudentControllerTest {

    private static final String LOGIN = "agent";
    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private UserRepository userRepository;

    private String token;

    @BeforeEach
    void authenticateUser() throws Exception {
        token = createUserAndLogin();
    }

    @AfterEach
    void cleanDatabase() {
        studentRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createStudentReturnsCreatedStudent() throws Exception {
        // Vérifie la création d'un étudiant authentifié jusqu'à la base de test.
        mockMvc.perform(post("/api/students")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentRequest("jane.doe@example.com"))))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION,
                        org.hamcrest.Matchers.matchesPattern(".*/api/students/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));
    }

    @Test
    void findAllReturnsStudents() throws Exception {
        // Vérifie que l'API retourne la liste des étudiants enregistrés.
        studentRepository.save(student("jane.doe@example.com"));
        studentRepository.save(student("john.smith@example.com"));

        mockMvc.perform(get("/api/students")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void findByIdReturnsStudentDetails() throws Exception {
        // Vérifie la consultation détaillée d'un étudiant existant.
        Student savedStudent = studentRepository.save(student("jane.doe@example.com"));

        mockMvc.perform(get("/api/students/{id}", savedStudent.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedStudent.getId()))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    void updateStudentReturnsModifiedStudent() throws Exception {
        // Vérifie la modification complète d'un étudiant existant.
        Student savedStudent = studentRepository.save(student("jane.doe@example.com"));
        StudentRequestDTO request = studentRequest("jane.smith@example.com");
        request.setLastName("Smith");

        mockMvc.perform(put("/api/students/{id}", savedStudent.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.email").value("jane.smith@example.com"));
    }

    @Test
    void deleteStudentReturnsNoContent() throws Exception {
        // Vérifie que la suppression d'un étudiant existant retourne le statut attendu.
        Student savedStudent = studentRepository.save(student("jane.doe@example.com"));

        mockMvc.perform(delete("/api/students/{id}", savedStudent.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken()))
                .andExpect(status().isNoContent());
    }

    @Test
    void studentsEndpointRequiresAuthentication() throws Exception {
        // Vérifie que les routes étudiantes sont protégées par Spring Security.
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    private String createUserAndLogin() throws Exception {
        User user = new User();
        user.setFirstName("Library");
        user.setLastName("Agent");
        user.setLogin(LOGIN);
        user.setPassword(PASSWORD);
        userService.register(user);

        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setLogin(LOGIN);
        loginRequest.setPassword(PASSWORD);
        return mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private String bearerToken() {
        return "Bearer " + token;
    }

    private StudentRequestDTO studentRequest(String email) {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setEmail(email);
        request.setBirthDate(LocalDate.of(2000, 1, 1));
        return request;
    }

    private Student student(String email) {
        Student student = new Student();
        student.setFirstName("Jane");
        student.setLastName("Doe");
        student.setEmail(email);
        student.setBirthDate(LocalDate.of(2000, 1, 1));
        return student;
    }
}
