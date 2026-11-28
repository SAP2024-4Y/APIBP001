package com.university.api.controller;

import com.university.api.dto.CourseDto;
import com.university.api.dto.ErrorResponse;
import com.university.api.dto.PageResponse;
import com.university.api.service.CourseService;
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

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Tag(name = "Courses", description = "Manage the course catalogue including credits, pricing, and instructor assignment")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @Operation(
        operationId = "listCourses",
        summary = "List all courses (cursor-paginated)",
        description = """
            Returns a paginated list of courses using **cursor-based pagination**.

            ---

            **How it works:**

            Unlike offset pagination (`?page=2`), cursor pagination uses an opaque pointer to your \
            position in the dataset. Each response includes a `nextCursor` field — pass it as the \
            `after` parameter on your next request to get the following page. Omit `after` entirely \
            to start from the first record.

            **Why cursors instead of offsets?**
            Offset pagination skips or duplicates rows when records are inserted or deleted between \
            requests. Cursors are stable — your position is anchored to a specific record ID, so \
            inserts and deletes on other records never affect your page.

            **Cursor expiry:**
            Cursors are valid for **24 hours**. Passing an expired cursor returns `400 Bad Request` \
            with `"Pagination cursor has expired — please restart from the first page"`.

            ---

            **Response fields:**

            | Field        | Type    | Description |
            |--------------|---------|-------------|
            | `data`       | array   | The course records for this page |
            | `count`      | int     | Number of records returned |
            | `hasMore`    | boolean | `true` if more pages exist after this one |
            | `nextCursor` | string  | Pass as `after` to fetch the next page; absent on the last page |

            Each course includes the denormalized `instructorName` field alongside `instructorId` \
            so you do not need a second request to display the instructor's name.

            **Example flow:**
            ```
            GET /api/v1/courses?limit=2
            → { data: [...], hasMore: true, nextCursor: "aWQ6MjpleHA6MTc..." }

            GET /api/v1/courses?after=aWQ6MjpleHA6MTc...&limit=2
            → { data: [...], hasMore: false, nextCursor: null }
            ```
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page of courses returned successfully"),
        @ApiResponse(responseCode = "400", description = "Cursor is invalid or expired",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PageResponse<CourseDto>> listCourses(
            @Parameter(description = "Opaque cursor from the previous response's `nextCursor` field", example = "aWQ6MjpleHA6MTc...")
            @RequestParam(required = false) String after,
            @Parameter(description = "Number of records to return per page (max 100)", example = "20")
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(courseService.getCourses(after, Math.min(limit, 100)));
    }

    @GetMapping("/filter")
    @Operation(
        operationId = "filterCourses",
        summary = "Filter courses by status, category, and/or instructor",
        description = "Returns all courses matching the given filters. Omit a parameter to skip that filter."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Filtered courses returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<java.util.List<CourseDto>> filterCourses(
            @Parameter(description = "Filter by status: ACTIVE or INACTIVE")
            @RequestParam(required = false) com.university.api.model.CourseStatus status,
            @Parameter(description = "Filter by category, e.g. 'Computer Science'")
            @RequestParam(required = false) String category,
            @Parameter(description = "Filter by instructor (faculty) ID")
            @RequestParam(required = false) Long instructorId) {
        return ResponseEntity.ok(courseService.getCoursesFiltered(status, category, instructorId));
    }

    @GetMapping("/{id}")
    @Operation(
        operationId = "getCourse",
        summary = "Fetch a course by ID",
        description = "Retrieves the full record for a single course. The response includes the resolved `instructorName` alongside `instructorId`."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Course found and returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No course exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseDto> getCourse(
            @Parameter(description = "Numeric ID of the course", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourse(id));
    }

    @PostMapping
    @Operation(
        operationId = "createCourse",
        summary = "Create a course",
        description = """
            Creates a new course in the catalogue and returns the persisted entity with its generated `id`.

            **Required fields:** `code`, `title`, `credits`

            **Optional fields:** `description`, `category`, `status` (default: `ACTIVE`), `price`, `instructorId`

            Supplying `instructorId` links the course to an existing faculty member. \
            The resolved `instructorName` is returned in the response.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Course created — full record including generated `id` returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseDto> createCourse(@RequestBody CourseDto dto) {
        return ResponseEntity.status(201).body(courseService.createCourse(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        operationId = "replaceCourse",
        summary = "Replace a course (full update)",
        description = """
            Fully replaces an existing course record. All fields are overwritten with the values provided — \
            omitted optional fields are set to `null`. Use `PATCH /{id}` if you only want to update specific fields.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Course replaced — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No course exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseDto> updateCourse(
            @Parameter(description = "Numeric ID of the course to replace", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CourseDto dto) {
        return ResponseEntity.ok(courseService.updateCourse(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        operationId = "updateCourse",
        summary = "Update a course (partial)",
        description = """
            Partially updates a course record. Only the fields present in the request body are changed — \
            omitted fields retain their current values. Use `PUT /{id}` for a full replacement.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Course updated — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Validation failure on a provided field",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No course exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseDto> patchCourse(
            @Parameter(description = "Numeric ID of the course to update", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CourseDto dto) {
        return ResponseEntity.ok(courseService.patchCourse(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        operationId = "deleteCourse",
        summary = "Delete a course",
        description = "Permanently removes a course from the catalogue. This action is irreversible."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Course deleted — no content returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No course exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "Numeric ID of the course to delete", example = "1", required = true)
            @PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
