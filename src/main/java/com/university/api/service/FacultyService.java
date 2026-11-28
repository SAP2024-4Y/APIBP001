package com.university.api.service;

import com.university.api.dto.FacultyDto;
import com.university.api.model.Faculty;
import com.university.api.model.FacultyStatus;
import com.university.api.repository.FacultyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public List<FacultyDto> getFacultyFiltered(FacultyStatus status, String department) {
        if (status != null && department != null) {
            return facultyRepository.findByDepartmentAndStatus(department, status).stream().map(this::toDto).collect(Collectors.toList());
        } else if (status != null) {
            return facultyRepository.findByStatus(status).stream().map(this::toDto).collect(Collectors.toList());
        } else if (department != null) {
            return facultyRepository.findByDepartment(department).stream().map(this::toDto).collect(Collectors.toList());
        }
        return getAllFaculty();
    }

    public List<FacultyDto> getAllFaculty() {
        return facultyRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public FacultyDto getFaculty(Long id) {
        return facultyRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Faculty", id));
    }

    public FacultyDto createFaculty(FacultyDto dto) {
        Faculty faculty = new Faculty();
        faculty.setFirstName(dto.getFirstName());
        faculty.setLastName(dto.getLastName());
        faculty.setEmail(dto.getEmail());
        faculty.setDepartment(dto.getDepartment());
        faculty.setTitle(dto.getTitle());
        faculty.setStatus(dto.getStatus() != null ? dto.getStatus() : FacultyStatus.ACTIVE);
        return toDto(facultyRepository.save(faculty));
    }

    public FacultyDto updateFaculty(Long id, FacultyDto dto) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Faculty", id));
        faculty.setFirstName(dto.getFirstName());
        faculty.setLastName(dto.getLastName());
        faculty.setEmail(dto.getEmail());
        faculty.setDepartment(dto.getDepartment());
        faculty.setTitle(dto.getTitle());
        faculty.setStatus(dto.getStatus() != null ? dto.getStatus() : faculty.getStatus());
        return toDto(facultyRepository.save(faculty));
    }

    public FacultyDto patchFaculty(Long id, FacultyDto dto) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Faculty", id));
        if (dto.getFirstName() != null)  faculty.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null)   faculty.setLastName(dto.getLastName());
        if (dto.getEmail() != null)      faculty.setEmail(dto.getEmail());
        if (dto.getDepartment() != null) faculty.setDepartment(dto.getDepartment());
        if (dto.getTitle() != null)      faculty.setTitle(dto.getTitle());
        if (dto.getStatus() != null)     faculty.setStatus(dto.getStatus());
        return toDto(facultyRepository.save(faculty));
    }

    public void deleteFaculty(Long id) {
        if (!facultyRepository.existsById(id)) {
            throw new com.university.api.exception.ResourceNotFoundException("Faculty", id);
        }
        facultyRepository.deleteById(id);
    }

    private FacultyDto toDto(Faculty f) {
        return FacultyDto.builder()
                .id(f.getId())
                .firstName(f.getFirstName())
                .lastName(f.getLastName())
                .email(f.getEmail())
                .department(f.getDepartment())
                .title(f.getTitle())
                .status(f.getStatus())
                .createdAt(f.getCreatedAt())
                .updatedAt(f.getUpdatedAt())
                .build();
    }
}
