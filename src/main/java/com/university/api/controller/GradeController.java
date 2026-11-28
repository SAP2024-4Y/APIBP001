package com.university.api.controller;

import com.university.api.dto.GradeDto;
import com.university.api.dto.TranscriptDto;
import com.university.api.service.GradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Grades", description = "Assign and manage grades for enrollments; retrieve full student transcripts with cumulative GPA")
public class GradeController {

    private final GradeService gradeService;

    @GetMapping("/enrollments/{enrollmentId}/grade")
    @Operation(
        operationId = "getGradeByEnrollment",
        summary = "Get grade for an enrollment",
        description = "Returns the grade record for the specified enrollment, including letter grade, GPA points, and optional remarks."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Grade found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Grade or enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public GradeDto getGrade(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId) {
        return gradeService.getGradeByEnrollment(enrollmentId);
    }

    @PostMapping("/enrollments/{enrollmentId}/grade")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        operationId = "assignGrade",
        summary = "Assign a grade to an enrollment",
        description = """
            Assigns a letter grade to an enrollment and automatically sets its status to COMPLETED.

            **GPA scale:**
            | Grade  | Points |
            |--------|--------|
            | A+     | 4.0    |
            | A      | 4.0    |
            | A-     | 3.7    |
            | B+     | 3.3    |
            | B      | 3.0    |
            | B-     | 2.7    |
            | C+     | 2.3    |
            | C      | 2.0    |
            | C-     | 1.7    |
            | D      | 1.0    |
            | F      | 0.0    |

            Only `letterGrade` is required. `gpaPoints` is derived automatically from the grade.
            Returns 400 if a grade already exists for this enrollment — use PATCH to update it.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Grade assigned"),
        @ApiResponse(responseCode = "400", description = "Grade already exists or invalid input", content = @Content),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public GradeDto assignGrade(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId,
            @RequestBody GradeDto dto) {
        return gradeService.assignGrade(enrollmentId, dto);
    }

    @PatchMapping("/enrollments/{enrollmentId}/grade")
    @Operation(
        operationId = "updateGrade",
        summary = "Update a grade",
        description = "Updates `letterGrade` and/or `remarks` for an existing grade. `gpaPoints` is recalculated from the new `letterGrade`."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Grade updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Grade or enrollment not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public GradeDto updateGrade(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId,
            @RequestBody GradeDto dto) {
        return gradeService.updateGrade(enrollmentId, dto);
    }

    @GetMapping("/students/{studentId}/transcript")
    @Operation(
        operationId = "getTranscript",
        summary = "Get student transcript",
        description = """
            Returns the full academic transcript for a student:

            - All enrollment records with their grades
            - Cumulative GPA (average of all graded courses, 0.0–4.0, rounded to 2 decimal places)
            - Total credits earned from COMPLETED enrollments that have a grade

            Courses that are still ENROLLED or DROPPED without a grade contribute to the entries list
            but do not affect the cumulative GPA or total credits.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transcript returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
        @ApiResponse(responseCode = "404", description = "Student not found", content = @Content),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded", content = @Content)
    })
    public TranscriptDto getTranscript(
            @Parameter(description = "Student ID") @PathVariable Long studentId) {
        return gradeService.getTranscript(studentId);
    }
}
