package com.university.api.dto;

import com.university.api.model.FacultyStatus;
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
@Schema(description = "Faculty member record")
public class FacultyDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Anjali")
    private String firstName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Mehta")
    private String lastName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "anjali.mehta@university.edu")
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Computer Science")
    private String department;

    @Schema(description = "e.g. Professor, Associate Professor, Lecturer", example = "Associate Professor")
    private String title;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private FacultyStatus status;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
