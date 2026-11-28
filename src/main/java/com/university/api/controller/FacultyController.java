package com.university.api.controller;

import com.university.api.dto.FacultyDto;
import com.university.api.service.FacultyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/faculty")
@RequiredArgsConstructor
@Tag(name = "Faculty")
@SecurityRequirement(name = "bearerAuth")
public class FacultyController {

    private final FacultyService facultyService;

    @GetMapping
    @Operation(
        summary = "List all faculty members",
        description = """
            Returns a full (non-paginated) list of all faculty members.

            Each record includes department and academic title information.
            Use `GET /faculty/{id}` to fetch a single member's details.
            """
    )
    public ResponseEntity<List<FacultyDto>> listFaculty() {
        return ResponseEntity.ok(facultyService.getAllFaculty());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a faculty member by ID",
        description = """
            Retrieves the full record for a single faculty member by their numeric ID.

            Returns `404 Not Found` if no faculty member exists with the given ID.
            """
    )
    public ResponseEntity<FacultyDto> getFaculty(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFaculty(id));
    }

    @PostMapping
    @Operation(
        summary = "Create a new faculty member",
        description = """
            Creates a new faculty member and returns the persisted entity with its generated `id`.

            **Required fields:** `firstName`, `lastName`, `email`, `department`

            **Optional fields:** `title` (e.g. `Professor`, `Associate Professor`), `status` (default: `ACTIVE`)

            Returns `400 Bad Request` if required fields are missing or validation fails.
            """
    )
    public ResponseEntity<FacultyDto> createFaculty(@RequestBody FacultyDto dto) {
        return ResponseEntity.status(201).body(facultyService.createFaculty(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a faculty member",
        description = """
            Replaces all fields of an existing faculty member with the provided values (full update).

            Returns `404 Not Found` if no faculty member exists with the given ID.
            """
    )
    public ResponseEntity<FacultyDto> updateFaculty(@PathVariable Long id, @RequestBody FacultyDto dto) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Partially update a faculty member",
        description = """
            Updates only the provided fields of an existing faculty member. Omitted fields are left unchanged.

            Returns `404 Not Found` if no faculty member exists with the given ID.
            """
    )
    public ResponseEntity<FacultyDto> patchFaculty(@PathVariable Long id, @RequestBody FacultyDto dto) {
        return ResponseEntity.ok(facultyService.patchFaculty(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a faculty member",
        description = """
            Permanently deletes a faculty member by ID.

            Returns `204 No Content` on success, `404 Not Found` if the faculty member does not exist.
            """
    )
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.noContent().build();
    }
}
