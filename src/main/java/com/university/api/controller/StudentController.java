package com.university.api.controller;

import com.university.api.dto.ErrorResponse;
import com.university.api.dto.PageResponse;
import com.university.api.dto.StudentDto;
import com.university.api.service.StudentService;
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
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Manage student enrolment records including personal details, major, and status")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @Operation(
        operationId = "listStudents",
        summary = "List all students (cursor-paginated)",
        description = """
            Returns a paginated list of students using **cursor-based pagination**.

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
            | `data`       | array   | The student records for this page |
            | `count`      | int     | Number of records returned |
            | `hasMore`    | boolean | `true` if more pages exist after this one |
            | `nextCursor` | string  | Pass as `after` to fetch the next page; absent on the last page |

            **Example flow:**
            ```
            GET /api/v1/students?limit=2
            → { data: [...], hasMore: true, nextCursor: "aWQ6MjpleHA6MTc..." }

            GET /api/v1/students?after=aWQ6MjpleHA6MTc...&limit=2
            → { data: [...], hasMore: false, nextCursor: null }
            ```
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page of students returned successfully"),
        @ApiResponse(responseCode = "400", description = "Cursor is invalid or expired",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PageResponse<StudentDto>> listStudents(
            @Parameter(description = "Opaque cursor from the previous response's `nextCursor` field", example = "aWQ6MjpleHA6MTc...")
            @RequestParam(required = false) String after,
            @Parameter(description = "Number of records to return per page (max 100)", example = "20")
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(studentService.getStudents(after, Math.min(limit, 100)));
    }

    @GetMapping("/filter")
    @Operation(
        operationId = "filterStudents",
        summary = "Filter students by status and/or major",
        description = "Returns all students matching the given filters. Omit a parameter to skip that filter. Both filters can be combined."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Filtered students returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<java.util.List<StudentDto>> filterStudents(
            @Parameter(description = "Filter by status: ACTIVE or INACTIVE")
            @RequestParam(required = false) com.university.api.model.StudentStatus status,
            @Parameter(description = "Filter by major, e.g. 'Computer Science'")
            @RequestParam(required = false) String major) {
        return ResponseEntity.ok(studentService.getStudentsFiltered(status, major));
    }

    @GetMapping("/{id}")
    @Operation(
        operationId = "getStudent",
        summary = "Fetch a student by ID",
        description = "Retrieves the full record for a single student by their numeric ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student found and returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No student exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<StudentDto> getStudent(
            @Parameter(description = "Numeric ID of the student", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudent(id));
    }

    @PostMapping
    @Operation(
        operationId = "createStudent",
        summary = "Create a student",
        description = """
            Creates a new student record and returns the persisted entity with its generated `id`.

            **Required fields:** `firstName`, `lastName`, `email`

            **Optional fields:** `status` (default: `ACTIVE`), `major`, `enrollmentYear`
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Student created — full record including generated `id` returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<StudentDto> createStudent(@RequestBody StudentDto dto) {
        return ResponseEntity.status(201).body(studentService.createStudent(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        operationId = "replaceStudent",
        summary = "Replace a student (full update)",
        description = """
            Fully replaces an existing student record. All fields are overwritten with the values provided — \
            omitted optional fields are set to `null`. Use `PATCH /{id}` if you only want to update specific fields.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student replaced — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or validation failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No student exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<StudentDto> updateStudent(
            @Parameter(description = "Numeric ID of the student to replace", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody StudentDto dto) {
        return ResponseEntity.ok(studentService.updateStudent(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        operationId = "updateStudent",
        summary = "Update a student (partial)",
        description = """
            Partially updates a student record. Only the fields present in the request body are changed — \
            omitted fields retain their current values. Use `PUT /{id}` for a full replacement.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student updated — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Validation failure on a provided field",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No student exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<StudentDto> patchStudent(
            @Parameter(description = "Numeric ID of the student to update", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody StudentDto dto) {
        return ResponseEntity.ok(studentService.patchStudent(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        operationId = "deleteStudent",
        summary = "Delete a student",
        description = "Permanently removes a student record. This action is irreversible."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Student deleted — no content returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No student exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Numeric ID of the student to delete", example = "1", required = true)
            @PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
