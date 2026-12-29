package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
    void findAll_shouldReturnMappedStudents() {
        // Vérifie la récupération et le mapping de la liste des étudiants
        Student entity = new Student(1L, "Jean", "Dupont", "jean@exemple.fr");
        StudentResponseDTO dto = new StudentResponseDTO(1L, "Jean", "Dupont", "jean@exemple.fr");

        when(studentRepository.findAll()).thenReturn(List.of(entity));
        when(studentDtoMapper.toResponseDto(entity)).thenReturn(dto);

        List<StudentResponseDTO> result = studentService.findAll();

        assertEquals(1, result.size());
        assertEquals("jean@exemple.fr", result.get(0).email());
    }

    @Test
    void findById_shouldReturnStudent() {
        // Vérifie la consultation d'un étudiant existant par identifiant
        Student entity = new Student(1L, "Jean", "Dupont", "jean@exemple.fr");
        StudentResponseDTO dto = new StudentResponseDTO(1L, "Jean", "Dupont", "jean@exemple.fr");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(studentDtoMapper.toResponseDto(entity)).thenReturn(dto);

        StudentResponseDTO result = studentService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("Jean", result.firstName());
    }

    @Test
    void create_shouldPersistAndReturnStudent() {
        // Vérifie la création nominale d'un étudiant
        StudentRequestDTO request = new StudentRequestDTO("Jean", "Dupont", "jean@exemple.fr");
        Student entity = new Student(null, "Jean", "Dupont", "jean@exemple.fr");
        Student saved = new Student(1L, "Jean", "Dupont", "jean@exemple.fr");
        StudentResponseDTO expected = new StudentResponseDTO(1L, "Jean", "Dupont", "jean@exemple.fr");

        when(studentRepository.existsByEmailIgnoreCase("jean@exemple.fr")).thenReturn(false);
        when(studentDtoMapper.toEntity(any(StudentRequestDTO.class))).thenReturn(entity);
        when(studentRepository.save(entity)).thenReturn(saved);
        when(studentDtoMapper.toResponseDto(saved)).thenReturn(expected);

        StudentResponseDTO result = studentService.create(request);

        assertEquals(1L, result.id());
        assertEquals("Dupont", result.lastName());
    }

    @Test
    void update_shouldReturnUpdatedStudent() {
        // Vérifie la mise à jour nominale d'un étudiant existant
        Student existing = new Student(1L, "Jean", "Dupont", "jean@exemple.fr");
        StudentRequestDTO request = new StudentRequestDTO("Jean-Luc", "Dupont", "jean@exemple.fr");
        StudentResponseDTO expected = new StudentResponseDTO(1L, "Jean-Luc", "Dupont", "jean@exemple.fr");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmailIgnoreCaseAndIdNot("jean@exemple.fr", 1L)).thenReturn(false);
        when(studentDtoMapper.toResponseDto(existing)).thenReturn(expected);

        StudentResponseDTO result = studentService.update(1L, request);

        assertEquals("Jean-Luc", result.firstName());
    }

    @Test
    void delete_shouldCompleteForExistingStudent() {
        // Vérifie la suppression nominale d'un étudiant existant
        Student existing = new Student(1L, "Jean", "Dupont", "jean@exemple.fr");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertDoesNotThrow(() -> studentService.delete(1L));
    }
}