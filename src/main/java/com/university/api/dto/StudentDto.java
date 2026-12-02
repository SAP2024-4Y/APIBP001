package com.university.api.dto;

import com.university.api.model.StudentStatus;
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
@Schema(description = "Student record")
public class StudentDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Riya")
    private String firstName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Sharma")
    private String lastName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "riya.sharma@student.edu")
    private String email;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private StudentStatus status;

    @Schema(example = "Computer Science")
    private String major;

    @Schema(example = "2023")
    private Integer enrollmentYear;

    @Deprecated
    @Schema(description = "Deprecated: use email as the canonical student identifier.", accessMode = Schema.AccessMode.READ_ONLY)
    private String legacyStudentCode;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
