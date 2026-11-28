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
@Schema(description = "Faculty member record")
public class FacultyDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Apurba")
    private String firstName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Chakarborty")
    private String lastName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "apurba.chakarborty@BITS.edu")
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Computer Science")
    private String department;

    @Schema(description = "e.g. Professor, Associate Professor, Lecturer", example = "Associate Professor")
    private String title;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private String status;
}
