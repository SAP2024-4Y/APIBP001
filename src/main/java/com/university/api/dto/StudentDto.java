package com.university.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "riya.sharma@university.edu")
    private String email;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private String status;

    @Schema(example = "Computer Science")
    private String major;

    @Schema(example = "2023")
    private Integer enrollmentYear;
}
