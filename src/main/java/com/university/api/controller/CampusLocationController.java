package com.university.api.controller;

import com.university.api.dto.CampusLocationDto;
import com.university.api.dto.GeoJsonFeatureCollection;
import com.university.api.service.CampusLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Campus Locations")
@SecurityRequirement(name = "bearerAuth")
public class CampusLocationController {

    private final CampusLocationService locationService;

    @GetMapping
    @Operation(
        summary = "List all campus locations",
        description = """
            Returns a full (non-paginated) list of all campus locations.

            Each record includes the location type (e.g. `CLASSROOM`, `LAB`, `AUDITORIUM`),
            building/room details, seating capacity, and GPS coordinates.
            """
    )
    public ResponseEntity<List<CampusLocationDto>> listLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a campus location by ID",
        description = """
            Retrieves the full record for a single campus location by its numeric ID.

            Returns `404 Not Found` if no location exists with the given ID.
            """
    )
    public ResponseEntity<CampusLocationDto> getLocation(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.getLocation(id));
    }

    @GetMapping("/nearby")
    @Operation(
        summary = "Find locations near a coordinate (GeoJSON)",
        description = """
            Returns all campus locations within `radius_km` kilometres of the given GPS coordinate,
            as a **GeoJSON FeatureCollection**.

            Each feature's `properties` mirrors the `CampusLocation` fields and includes a
            `distanceKm` value indicating the calculated distance from the query point.
            Features are ordered by ascending distance.

            | Parameter    | Type   | Required | Default | Description |
            |--------------|--------|----------|---------|-------------|
            | `latitude`   | number | Yes      | —       | WGS-84 decimal degrees (−90 to 90) |
            | `longitude`  | number | Yes      | —       | WGS-84 decimal degrees (−180 to 180) |
            | `radius_km`  | number | No       | 1.0     | Search radius in kilometres |

            **Example:** `/api/v1/locations/nearby?latitude=40.7128&longitude=-74.0060&radius_km=0.5`
            """
    )
    public ResponseEntity<GeoJsonFeatureCollection> nearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "1.0") double radius_km) {
        return ResponseEntity.ok(locationService.getNearbyLocations(latitude, longitude, radius_km));
    }
}
