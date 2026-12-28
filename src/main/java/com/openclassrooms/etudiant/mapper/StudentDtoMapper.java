package com.openclassrooms.etudiant.mapper;

import com.openclassrooms.etudiant.dto.StudentRequestDTO;
import com.openclassrooms.etudiant.dto.StudentResponseDTO;
import com.openclassrooms.etudiant.entities.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StudentDtoMapper {

    @Mapping(target = "id", ignore = true)
    Student toEntity(StudentRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(StudentRequestDTO dto, @MappingTarget Student entity);

    StudentResponseDTO toResponseDto(Student entity);
}