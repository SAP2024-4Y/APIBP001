package com.university.api.dto;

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
@Schema(description = "Course schedule record")
public class CourseScheduleDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long courseId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from courseId")
    private String courseTitle;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long locationId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved from locationId")
    private String locationName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "2027-03-10T09:00:00")
    private LocalDateTime startTime;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "2027-03-10T11:00:00")
    private LocalDateTime endTime;

    @Schema(description = "iCal RRULE string", example = "FREQ=WEEKLY;BYDAY=MO")
    private String recurrenceRule;

    @Schema(description = "SCHEDULED, CANCELLED, or COMPLETED", example = "SCHEDULED")
    private String status;
}
