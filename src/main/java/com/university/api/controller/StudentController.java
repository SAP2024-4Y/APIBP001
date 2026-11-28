package com.university.api.controller;

import com.university.api.dto.PageResponse;
import com.university.api.dto.StudentDto;
import com.university.api.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @Operation(
        summary = "List students with cursor pagination",
        description = """
            Returns a paginated list of all students.

            Uses **cursor-based pagination** — pass the `nextCursor` from the previous response as `after` to get the next page.
            Omit `after` to start from the beginning.

            | Parameter | Type   | Default | Max | Description |
            |-----------|--------|---------|-----|-------------|
            | `after`   | string | —       | —   | Opaque cursor from previous response |
            | `limit`   | int    | 20      | 100 | Number of records to return |

            When `nextCursor` is absent in the response, you have reached the last page.
            """
    )
    public ResponseEntity<PageResponse<StudentDto>> listStudents(
            @RequestParam(required = false) String after,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(studentService.getStudents(after, Math.min(limit, 100)));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a student by ID",
        description = """
            Retrieves the full record for a single student by their numeric ID.

            Returns `404 Not Found` if no student exists with the given ID.
            """
    )
    public ResponseEntity<StudentDto> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudent(id));
    }

    @PostMapping
    @Operation(
        summary = "Create a new student",
        description = """
            Creates a new student record and returns the persisted entity with its generated `id`.

            **Required fields:** `firstName`, `lastName`, `email`

            **Optional fields:** `status` (default: `ACTIVE`), `major`, `enrollmentYear`

            Returns `400 Bad Request` if required fields are missing or validation fails.
            """
    )
    public ResponseEntity<StudentDto> createStudent(@RequestBody StudentDto dto) {
        return ResponseEntity.status(201).body(studentService.createStudent(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a student",
        description = """
            Replaces all fields of an existing student with the provided values (full update).

            Returns `404 Not Found` if no student exists with the given ID.
            """
    )
    public ResponseEntity<StudentDto> updateStudent(@PathVariable Long id, @RequestBody StudentDto dto) {
        return ResponseEntity.ok(studentService.updateStudent(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Partially update a student",
        description = """
            Updates only the provided fields of an existing student. Omitted fields are left unchanged.

            Returns `404 Not Found` if no student exists with the given ID.
            """
    )
    public ResponseEntity<StudentDto> patchStudent(@PathVariable Long id, @RequestBody StudentDto dto) {
        return ResponseEntity.ok(studentService.patchStudent(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a student",
        description = """
            Permanently deletes a student by ID.

            Returns `204 No Content` on success, `404 Not Found` if the student does not exist.
            """
    )
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
