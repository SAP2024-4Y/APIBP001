package com.university.api.controller;

import com.university.api.dto.CourseDto;
import com.university.api.dto.PageResponse;
import com.university.api.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Tag(name = "Courses")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @Operation(
        summary = "List courses with cursor pagination",
        description = """
            Returns a paginated list of all courses.

            Uses **cursor-based pagination** — pass the `nextCursor` from the previous response as `after` to get the next page.

            | Parameter | Type   | Default | Max | Description |
            |-----------|--------|---------|-----|-------------|
            | `after`   | string | —       | —   | Opaque cursor from previous response |
            | `limit`   | int    | 20      | 100 | Number of records to return |

            Each course includes `instructorName` (denormalized) alongside the `instructorId` foreign key.
            """
    )
    public ResponseEntity<PageResponse<CourseDto>> listCourses(
            @RequestParam(required = false) String after,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(courseService.getCourses(after, Math.min(limit, 100)));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a course by ID",
        description = """
            Retrieves the full record for a single course by its numeric ID.

            The response includes the resolved `instructorName` in addition to the `instructorId`.

            Returns `404 Not Found` if no course exists with the given ID.
            """
    )
    public ResponseEntity<CourseDto> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourse(id));
    }

    @PostMapping
    @Operation(
        summary = "Create a new course",
        description = """
            Creates a new course and returns the persisted entity with its generated `id`.

            **Required fields:** `code`, `title`, `credits`

            **Optional fields:** `description`, `category`, `status` (default: `ACTIVE`), `price`, `instructorId`

            Returns `400 Bad Request` if required fields are missing or validation fails.
            """
    )
    public ResponseEntity<CourseDto> createCourse(@RequestBody CourseDto dto) {
        return ResponseEntity.status(201).body(courseService.createCourse(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a course",
        description = """
            Replaces all fields of an existing course with the provided values (full update).

            Returns `404 Not Found` if no course exists with the given ID.
            """
    )
    public ResponseEntity<CourseDto> updateCourse(@PathVariable Long id, @RequestBody CourseDto dto) {
        return ResponseEntity.ok(courseService.updateCourse(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Partially update a course",
        description = """
            Updates only the provided fields of an existing course. Omitted fields are left unchanged.

            Returns `404 Not Found` if no course exists with the given ID.
            """
    )
    public ResponseEntity<CourseDto> patchCourse(@PathVariable Long id, @RequestBody CourseDto dto) {
        return ResponseEntity.ok(courseService.patchCourse(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a course",
        description = """
            Permanently deletes a course by ID.

            Returns `204 No Content` on success, `404 Not Found` if the course does not exist.
            """
    )
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
