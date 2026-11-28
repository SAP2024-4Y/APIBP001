package com.university.api.service;

import com.university.api.dto.GradeDto;
import com.university.api.dto.TranscriptDto;
import com.university.api.exception.ResourceNotFoundException;
import com.university.api.model.*;
import com.university.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public GradeDto getGradeByEnrollment(Long enrollmentId) {
        return gradeRepository.findByEnrollmentId(enrollmentId).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Grade for enrollment", enrollmentId));
    }

    public GradeDto assignGrade(Long enrollmentId, GradeDto dto) {
        if (gradeRepository.existsByEnrollmentId(enrollmentId)) {
            throw new IllegalArgumentException(
                    "A grade already exists for enrollment " + enrollmentId + ". Use PATCH to update it.");
        }
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));

        Grade grade = new Grade();
        grade.setEnrollment(enrollment);
        grade.setLetterGrade(dto.getLetterGrade());
        grade.setGpaPoints(dto.getLetterGrade().getGpaPoints());
        grade.setRemarks(dto.getRemarks());

        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollmentRepository.save(enrollment);

        return toDto(gradeRepository.save(grade));
    }

    public GradeDto updateGrade(Long enrollmentId, GradeDto dto) {
        Grade grade = gradeRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade for enrollment", enrollmentId));
        if (dto.getLetterGrade() != null) {
            grade.setLetterGrade(dto.getLetterGrade());
            grade.setGpaPoints(dto.getLetterGrade().getGpaPoints());
        }
        if (dto.getRemarks() != null) grade.setRemarks(dto.getRemarks());
        return toDto(gradeRepository.save(grade));
    }

    public TranscriptDto getTranscript(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);

        List<TranscriptDto.TranscriptEntryDto> entries = enrollments.stream().map(e -> {
            Grade g = gradeRepository.findByEnrollmentId(e.getId()).orElse(null);
            Course c = e.getCourse();
            return TranscriptDto.TranscriptEntryDto.builder()
                    .enrollmentId(e.getId())
                    .courseCode(c != null ? c.getCode() : null)
                    .courseTitle(c != null ? c.getTitle() : null)
                    .credits(c != null ? c.getCredits() : null)
                    .enrollmentStatus(e.getStatus() != null ? e.getStatus().name() : null)
                    .letterGrade(g != null && g.getLetterGrade() != null ? g.getLetterGrade().getDisplay() : null)
                    .gpaPoints(g != null ? g.getGpaPoints() : null)
                    .remarks(g != null ? g.getRemarks() : null)
                    .build();
        }).collect(Collectors.toList());

        List<TranscriptDto.TranscriptEntryDto> graded = entries.stream()
                .filter(e -> e.getGpaPoints() != null).collect(Collectors.toList());

        double cumulativeGpa = graded.isEmpty() ? 0.0
                : graded.stream().mapToDouble(TranscriptDto.TranscriptEntryDto::getGpaPoints).average().orElse(0.0);

        int totalCredits = graded.stream()
                .filter(e -> "COMPLETED".equals(e.getEnrollmentStatus()) && e.getCredits() != null)
                .mapToInt(TranscriptDto.TranscriptEntryDto::getCredits).sum();

        return TranscriptDto.builder()
                .studentId(student.getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .email(student.getEmail())
                .cumulativeGpa(Math.round(cumulativeGpa * 100.0) / 100.0)
                .totalCredits(totalCredits)
                .entries(entries)
                .build();
    }

    private GradeDto toDto(Grade g) {
        Enrollment e = g.getEnrollment();
        Student s = e != null ? e.getStudent() : null;
        Course c = e != null ? e.getCourse() : null;
        return GradeDto.builder()
                .id(g.getId())
                .enrollmentId(e != null ? e.getId() : null)
                .studentName(s != null ? s.getFirstName() + " " + s.getLastName() : null)
                .courseTitle(c != null ? c.getTitle() : null)
                .letterGrade(g.getLetterGrade())
                .gpaPoints(g.getGpaPoints())
                .remarks(g.getRemarks())
                .gradedAt(g.getGradedAt())
                .updatedAt(g.getUpdatedAt())
                .build();
    }
}
