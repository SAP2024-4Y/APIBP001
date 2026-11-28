package com.university.api.controller;

import com.university.api.dto.CampusLocationDto;
import com.university.api.dto.ErrorResponse;
import com.university.api.dto.GeoJsonFeatureCollection;
import com.university.api.service.CampusLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Campus Locations", description = "Manage physical campus locations — classrooms, labs, and auditoriums — with GPS coordinates and capacity")
@SecurityRequirement(name = "bearerAuth")
public class CampusLocationController {

    private final CampusLocationService locationService;

    @GetMapping
    @Operation(
        operationId = "listLocations",
        summary = "List all campus locations",
        description = """
            Returns the complete (non-paginated) list of all campus locations.

            Each record includes the location type (`CLASSROOM`, `LAB`, `AUDITORIUM`), \
            building and room details, seating capacity, and GPS coordinates (WGS-84).
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Full list of campus locations returned successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<CampusLocationDto>> listLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @GetMapping("/{id}")
    @Operation(
        operationId = "getLocation",
        summary = "Fetch a campus location by ID",
        description = "Retrieves the full record for a single campus location by its numeric ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Campus location found and returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No campus location exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CampusLocationDto> getLocation(
            @Parameter(description = "Numeric ID of the campus location", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(locationService.getLocation(id));
    }

    @GetMapping("/nearby")
    @Operation(
        operationId = "findNearbyLocations",
        summary = "Find nearby locations (GeoJSON)",
        description = """
            Returns all campus locations within `radius_km` kilometres of the given GPS coordinate, \
            formatted as a **GeoJSON FeatureCollection** (RFC 7946).

            Distance is calculated using the **Haversine formula** (great-circle distance over the \
            curved Earth surface). Each feature's `properties` object mirrors the standard \
            `CampusLocation` fields and adds a `distance_km` value showing how far that location is \
            from your query point. Results are ordered by ascending distance (nearest first).

            **Coordinate system:** WGS-84 decimal degrees (the same system used by GPS and Google Maps).

            **Example request:**
            ```
            GET /api/v1/locations/nearby?latitude=40.7128&longitude=-74.0060&radius_km=1.0
            ```
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "GeoJSON FeatureCollection of matching locations returned (may be empty if none found within radius)"),
        @ApiResponse(responseCode = "400", description = "Missing or invalid coordinate values",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<GeoJsonFeatureCollection> nearby(
            @Parameter(description = "WGS-84 latitude of the query point (−90 to 90)", example = "40.7128", required = true)
            @RequestParam double latitude,
            @Parameter(description = "WGS-84 longitude of the query point (−180 to 180)", example = "-74.0060", required = true)
            @RequestParam double longitude,
            @Parameter(description = "Search radius in kilometres", example = "1.0")
            @RequestParam(defaultValue = "1.0") double radius_km) {
        return ResponseEntity.ok(locationService.getNearbyLocations(latitude, longitude, radius_km));
    }

    @PostMapping
    @Operation(
        operationId = "createLocation",
        summary = "Create a campus location",
        description = """
            Creates a new campus location and returns the persisted entity with its generated `id`.

            **Required fields:** `name`, `type`, `building`

            **Optional fields:** `room`, `capacity`, `latitude`, `longitude`, `address`

            Providing `latitude` and `longitude` enables this location to appear in `/nearby` search results.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Location created — full record including generated `id` returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CampusLocationDto> createLocation(@RequestBody CampusLocationDto dto) {
        return ResponseEntity.status(201).body(locationService.createLocation(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        operationId = "replaceLocation",
        summary = "Replace a campus location (full update)",
        description = """
            Fully replaces an existing campus location record. All fields are overwritten with the values \
            provided — omitted optional fields are set to `null`. Use `PATCH /{id}` if you only want to \
            update specific fields.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Location replaced — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No campus location exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CampusLocationDto> updateLocation(
            @Parameter(description = "Numeric ID of the campus location to replace", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CampusLocationDto dto) {
        return ResponseEntity.ok(locationService.updateLocation(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        operationId = "updateLocation",
        summary = "Update a campus location (partial)",
        description = """
            Partially updates a campus location record. Only the fields present in the request body are \
            changed — omitted fields retain their current values. Use `PUT /{id}` for a full replacement.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Location updated — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Validation failure on a provided field",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No campus location exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CampusLocationDto> patchLocation(
            @Parameter(description = "Numeric ID of the campus location to update", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CampusLocationDto dto) {
        return ResponseEntity.ok(locationService.patchLocation(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        operationId = "deleteLocation",
        summary = "Delete a campus location",
        description = "Permanently removes a campus location. This action is irreversible. Schedules referencing this location will have their `locationId` set to null."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Location deleted — no content returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No campus location exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteLocation(
            @Parameter(description = "Numeric ID of the campus location to delete", example = "1", required = true)
            @PathVariable Long id) {
        locationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
}
