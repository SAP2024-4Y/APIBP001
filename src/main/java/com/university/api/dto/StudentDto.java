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

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Ansh")
    private String firstName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Biraj")
    private String lastName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "ansh.birj@BITS.edu")
    private String email;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private String status;

    @Schema(example = "Computer Science")
    private String major;

    @Schema(example = "2023")
    private Integer enrollmentYear;
}
