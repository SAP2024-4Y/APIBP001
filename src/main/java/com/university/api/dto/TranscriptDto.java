package com.university.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Full academic transcript for a student")
public class TranscriptDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long studentId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String studentName;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String email;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Cumulative GPA across all graded courses (0.0–4.0)")
    private Double cumulativeGpa;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Total credits earned from COMPLETED enrollments with grades")
    private Integer totalCredits;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private List<TranscriptEntryDto> entries;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TranscriptEntryDto {
        private Long enrollmentId;
        private String courseCode;
        private String courseTitle;
        private Integer credits;
        private String enrollmentStatus;
        private String letterGrade;
        private Double gpaPoints;
        private String remarks;
    }
}
