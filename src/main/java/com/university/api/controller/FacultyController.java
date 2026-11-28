package com.university.api.controller;

import com.university.api.dto.ErrorResponse;
import com.university.api.dto.FacultyDto;
import com.university.api.service.FacultyService;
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
@RequestMapping("/api/v1/faculty")
@RequiredArgsConstructor
@Tag(name = "Faculty", description = "Manage faculty members — instructors who can be assigned to courses")
@SecurityRequirement(name = "bearerAuth")
public class FacultyController {

    private final FacultyService facultyService;

    @GetMapping
    @Operation(
        operationId = "listFaculty",
        summary = "List all faculty members",
        description = """
            Returns the complete (non-paginated) list of all faculty members.

            Each record includes the member's department, academic title, and status. \
            Use `GET /faculty/{id}` to fetch a single member's details.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Full list of faculty returned successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<FacultyDto>> listFaculty() {
        return ResponseEntity.ok(facultyService.getAllFaculty());
    }

    @GetMapping("/filter")
    @Operation(
        operationId = "filterFaculty",
        summary = "Filter faculty by status and/or department",
        description = "Returns all faculty members matching the given filters. Omit a parameter to skip that filter."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Filtered faculty returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<FacultyDto>> filterFaculty(
            @Parameter(description = "Filter by status: ACTIVE or INACTIVE")
            @RequestParam(required = false) com.university.api.model.FacultyStatus status,
            @Parameter(description = "Filter by department, e.g. 'Computer Science'")
            @RequestParam(required = false) String department) {
        return ResponseEntity.ok(facultyService.getFacultyFiltered(status, department));
    }

    @GetMapping("/{id}")
    @Operation(
        operationId = "getFaculty",
        summary = "Fetch a faculty member by ID",
        description = "Retrieves the full record for a single faculty member by their numeric ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Faculty member found and returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No faculty member exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FacultyDto> getFaculty(
            @Parameter(description = "Numeric ID of the faculty member", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFaculty(id));
    }

    @PostMapping
    @Operation(
        operationId = "createFaculty",
        summary = "Create a faculty member",
        description = """
            Creates a new faculty member and returns the persisted entity with its generated `id`.

            **Required fields:** `firstName`, `lastName`, `email`, `department`

            **Optional fields:** `title` (e.g. `Professor`, `Associate Professor`, `Lecturer`), \
            `status` (default: `ACTIVE`)
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Faculty member created — full record including generated `id` returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FacultyDto> createFaculty(@RequestBody FacultyDto dto) {
        return ResponseEntity.status(201).body(facultyService.createFaculty(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        operationId = "replaceFaculty",
        summary = "Replace a faculty member (full update)",
        description = """
            Fully replaces an existing faculty record. All fields are overwritten with the values provided — \
            omitted optional fields are set to `null`. Use `PATCH /{id}` if you only want to update specific fields.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Faculty member replaced — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No faculty member exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FacultyDto> updateFaculty(
            @Parameter(description = "Numeric ID of the faculty member to replace", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody FacultyDto dto) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        operationId = "updateFaculty",
        summary = "Update a faculty member (partial)",
        description = """
            Partially updates a faculty record. Only the fields present in the request body are changed — \
            omitted fields retain their current values. Use `PUT /{id}` for a full replacement.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Faculty member updated — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Validation failure on a provided field",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No faculty member exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FacultyDto> patchFaculty(
            @Parameter(description = "Numeric ID of the faculty member to update", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody FacultyDto dto) {
        return ResponseEntity.ok(facultyService.patchFaculty(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        operationId = "deleteFaculty",
        summary = "Delete a faculty member",
        description = "Permanently removes a faculty member. This action is irreversible. Note: courses linked to this instructor will have their `instructorId` set to null."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Faculty member deleted — no content returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No faculty member exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteFaculty(
            @Parameter(description = "Numeric ID of the faculty member to delete", example = "1", required = true)
            @PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.noContent().build();
    }
}
