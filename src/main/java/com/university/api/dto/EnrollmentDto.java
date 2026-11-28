package com.university.api.dto;

import com.university.api.model.EnrollmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Enrollment record linking a student to a course")
public class EnrollmentDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long studentId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from studentId")
    private String studentName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long courseId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from courseId")
    private String courseTitle;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from courseId")
    private String courseCode;

    @Schema(description = "ENROLLED, DROPPED, or COMPLETED", example = "ENROLLED")
    private EnrollmentStatus status;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime enrolledAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
