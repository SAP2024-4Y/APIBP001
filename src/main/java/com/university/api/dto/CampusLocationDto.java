package com.university.api.dto;

import com.university.api.model.LocationType;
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
@Schema(description = "Campus location record")
public class CampusLocationDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated ID")
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Main Lecture Hall")
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "CLASSROOM, LAB, or AUDITORIUM", example = "CLASSROOM")
    private LocationType type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Block A")
    private String building;

    @Schema(example = "101")
    private String room;

    @Schema(example = "120")
    private Integer capacity;

    @Schema(example = "18.5204")
    private Double latitude;

    @Schema(example = "73.8567")
    private Double longitude;

    @Schema(example = "Block A, Main Campus, Pune")
    private String address;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Populated only in /locations/nearby responses")
    private Double distanceKm;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
