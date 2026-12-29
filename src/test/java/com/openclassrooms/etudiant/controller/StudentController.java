package com.openclassrooms.etudiant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.etudiant.dto.LoginRequestDTO;
import com.openclassrooms.etudiant.dto.RegisterDTO;
import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.repository.StudentRepository;
import com.openclassrooms.etudiant.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class StudentControllerTest {

    @Container
    static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.4");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    private String bearerToken;

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mySQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", mySQLContainer::getUsername);
        registry.add("spring.datasource.password", mySQLContainer::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
    }

    @BeforeEach
    void authenticate() throws Exception {
        // Prépare un utilisateur de test et récupère un JWT valide pour les routes protégées
        String login = "student_tester";
        String password = "Password123!";

        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setFirstName("Test");
        registerDTO.setLastName("User");
        registerDTO.setLogin(login);
        registerDTO.setPassword(password);

        mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isCreated());

        LoginRequestDTO loginDTO = new LoginRequestDTO();
        loginDTO.setLogin(login);
        loginDTO.setPassword(password);

        MvcResult loginResult = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andReturn();

        String rawToken = loginResult.getResponse().getContentAsString().trim();
        // Si le contrôleur renvoie un JSON {"token":"..."}, adapte ici
        bearerToken = rawToken.startsWith("{")
                ? "Bearer " + objectMapper.readTree(rawToken).path("token").asText()
                : "Bearer " + rawToken.replace("\"", "");
    }

    @AfterEach
    void cleanDatabase() {
        studentRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void crudLifecycle_shouldCreateReadUpdateAndDeleteStudent() throws Exception {
        // Teste le cycle nominal complet sur /api/students avec MySQL via Testcontainers
        StudentRequestDTO createDto = new StudentRequestDTO("Marie", "Curie", "marie.curie@exemple.fr");

        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("marie.curie@exemple.fr"))
                .andReturn();

        Long createdId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/students")
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students/{id}", createdId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Marie"));

        StudentRequestDTO updateDto = new StudentRequestDTO("Marie-Sklodowska", "Curie", "marie.curie@exemple.fr");

        mockMvc.perform(put("/api/students/{id}", createdId)
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Marie-Sklodowska"));

        mockMvc.perform(delete("/api/students/{id}", createdId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isNoContent());
    }
}