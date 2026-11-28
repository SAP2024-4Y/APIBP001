package com.university.api.dto;

import com.university.api.model.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Course record")
public class CourseDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "CS401")
    private String code;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Distributed Systems")
    private String title;

    @Schema(example = "Principles of distributed computing and system design.")
    private String description;

    @Schema(example = "Computer Science")
    private String category;

    @Schema(description = "ACTIVE or INACTIVE", example = "ACTIVE")
    private CourseStatus status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "4")
    private Integer credits;

    @Schema(example = "1200.00")
    private BigDecimal price;

    @Schema(example = "1")
    private Long instructorId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from instructorId")
    private String instructorName;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
