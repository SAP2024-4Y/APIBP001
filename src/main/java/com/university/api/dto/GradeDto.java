package com.university.api.dto;

import com.university.api.model.LetterGrade;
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
@Schema(description = "Grade assigned to an enrollment")
public class GradeDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long enrollmentId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String studentName;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String courseTitle;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "A_PLUS, A, A_MINUS, B_PLUS, B, B_MINUS, C_PLUS, C, C_MINUS, D, F", example = "A")
    private LetterGrade letterGrade;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "GPA points derived from letterGrade (0.0–4.0)")
    private Double gpaPoints;

    @Schema(example = "Excellent performance")
    private String remarks;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime gradedAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
