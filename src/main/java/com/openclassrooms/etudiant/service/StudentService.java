package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentDtoMapper studentDtoMapper;

    public List<StudentResponseDTO> findAll() {
        return studentRepository.findAll()
                .stream()
                .map(studentDtoMapper::toResponseDto)
                .toList();
    }

    public StudentResponseDTO findById(Long id) {
        return studentDtoMapper.toResponseDto(getStudentOrThrow(id));
    }

    @Transactional
    public StudentResponseDTO create(StudentRequestDTO request) {
        String normalizedEmail = request.email().trim();
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Un étudiant avec cet email existe déjà");
        }

        Student student = studentDtoMapper.toEntity(
                new StudentRequestDTO(
                        request.firstName().trim(),
                        request.lastName().trim(),
                        normalizedEmail
                )
        );
        return studentDtoMapper.toResponseDto(studentRepository.save(student));
    }

    @Transactional
    public StudentResponseDTO update(Long id, StudentRequestDTO request) {
        Student student = getStudentOrThrow(id);
        String normalizedEmail = request.email().trim();

        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new IllegalArgumentException("Un autre étudiant utilise déjà cet email");
        }

        studentDtoMapper.updateEntityFromDto(
                new StudentRequestDTO(
                        request.firstName().trim(),
                        request.lastName().trim(),
                        normalizedEmail
                ),
                student
        );
        return studentDtoMapper.toResponseDto(student);
    }

    @Transactional
    public void delete(Long id) {
        Student student = getStudentOrThrow(id);
        studentRepository.delete(student);
    }

    private Student getStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Étudiant introuvable avec l'id : " + id));
    }
}