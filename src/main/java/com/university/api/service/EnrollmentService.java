package com.university.api.service;

import com.university.api.dto.EnrollmentDto;
import com.university.api.exception.ResourceNotFoundException;
import com.university.api.model.*;
import com.university.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public List<EnrollmentDto> getEnrollmentsByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public List<EnrollmentDto> getEnrollmentsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course", courseId);
        }
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public EnrollmentDto getEnrollment(Long id) {
        return enrollmentRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", id));
    }

    public EnrollmentDto createEnrollment(EnrollmentDto dto) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(dto.getStudentId(), dto.getCourseId())) {
            throw new IllegalArgumentException(
                    "Student " + dto.getStudentId() + " is already enrolled in course " + dto.getCourseId());
        }
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", dto.getStudentId()));
        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", dto.getCourseId()));

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(dto.getStatus() != null ? dto.getStatus() : EnrollmentStatus.ENROLLED);
        return toDto(enrollmentRepository.save(enrollment));
    }

    public EnrollmentDto updateEnrollmentStatus(Long id, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", id));
        enrollment.setStatus(status);
        return toDto(enrollmentRepository.save(enrollment));
    }

    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enrollment", id);
        }
        enrollmentRepository.deleteById(id);
    }

    private EnrollmentDto toDto(Enrollment e) {
        Student s = e.getStudent();
        Course c = e.getCourse();
        return EnrollmentDto.builder()
                .id(e.getId())
                .studentId(s != null ? s.getId() : null)
                .studentName(s != null ? s.getFirstName() + " " + s.getLastName() : null)
                .courseId(c != null ? c.getId() : null)
                .courseTitle(c != null ? c.getTitle() : null)
                .courseCode(c != null ? c.getCode() : null)
                .status(e.getStatus())
                .enrolledAt(e.getEnrolledAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
