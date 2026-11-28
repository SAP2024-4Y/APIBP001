package com.university.api.controller;

import com.university.api.dto.EnrollmentDto;
import com.university.api.model.EnrollmentStatus;
import com.university.api.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Enrollments", description = "Enroll students into courses, track enrollment status (ENROLLED → DROPPED or COMPLETED), and query enrollments by student or course")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @GetMapping("/students/{studentId}/enrollments")
    @Operation(
        operationId = "listEnrollmentsByStudent",
        summary = "List enrollments for a student",
        description = "Returns all enrollment records for the given student, including course details and current status."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enrollments returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Student not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public List<EnrollmentDto> getEnrollmentsByStudent(
            @Parameter(description = "Student ID") @PathVariable Long studentId) {
        return enrollmentService.getEnrollmentsByStudent(studentId);
    }

    @GetMapping("/courses/{courseId}/enrollments")
    @Operation(
        operationId = "listEnrollmentsByCourse",
        summary = "List enrollments for a course",
        description = "Returns all enrollment records for the given course, including student details and current status."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enrollments returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Course not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public List<EnrollmentDto> getEnrollmentsByCourse(
            @Parameter(description = "Course ID") @PathVariable Long courseId) {
        return enrollmentService.getEnrollmentsByCourse(courseId);
    }

    @GetMapping("/enrollments/{id}")
    @Operation(
        operationId = "getEnrollment",
        summary = "Get a single enrollment",
        description = "Fetch a single enrollment record by its ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enrollment found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public EnrollmentDto getEnrollment(
            @Parameter(description = "Enrollment ID") @PathVariable Long id) {
        return enrollmentService.getEnrollment(id);
    }

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        operationId = "createEnrollment",
        summary = "Enroll a student in a course",
        description = "Creates a new enrollment linking a student to a course. Fails with 400 if the student is already enrolled in that course. Status defaults to ENROLLED."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Enrollment created"),
        @ApiResponse(responseCode = "400", description = "Duplicate enrollment or invalid input", content = @Content),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Student or course not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public EnrollmentDto createEnrollment(@RequestBody EnrollmentDto dto) {
        return enrollmentService.createEnrollment(dto);
    }

    @PatchMapping("/enrollments/{id}/status")
    @Operation(
        operationId = "updateEnrollmentStatus",
        summary = "Update enrollment status",
        description = """
            Change the status of an enrollment. Allowed transitions:

            - **ENROLLED → DROPPED**: Student withdrew from the course
            - **ENROLLED → COMPLETED**: Course completed (also set automatically when a grade is assigned)

            Pass the new status as a plain string in the request body, e.g. `"DROPPED"`.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status updated"),
        @ApiResponse(responseCode = "400", description = "Invalid status value", content = @Content),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public EnrollmentDto updateEnrollmentStatus(
            @Parameter(description = "Enrollment ID") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "New status: ENROLLED, DROPPED, or COMPLETED",
                content = @Content(schema = @Schema(type = "string", example = "DROPPED")))
            @RequestBody String status) {
        return enrollmentService.updateEnrollmentStatus(id, EnrollmentStatus.valueOf(status.trim().toUpperCase()));
    }

    @DeleteMapping("/enrollments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        operationId = "deleteEnrollment",
        summary = "Delete an enrollment",
        description = "Permanently removes an enrollment record. This also removes any associated grade."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Enrollment deleted"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public void deleteEnrollment(
            @Parameter(description = "Enrollment ID") @PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
    }
}
