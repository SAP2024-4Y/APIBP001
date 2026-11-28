package com.university.api.controller;

import com.university.api.dto.CourseScheduleDto;
import com.university.api.dto.ErrorResponse;
import com.university.api.service.CourseScheduleService;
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
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "Course Schedules", description = "Book courses into locations and time slots — includes automatic conflict detection for room and instructor double-booking")
@SecurityRequirement(name = "bearerAuth")
public class CourseScheduleController {

    private final CourseScheduleService scheduleService;

    @GetMapping
    @Operation(
        operationId = "listSchedules",
        summary = "List all schedules (filterable by time window)",
        description = """
            Returns all course schedules. Optionally filter to a specific time window by providing \
            ISO 8601 `start` and `end` parameters.

            | Parameter | Type       | Required | Description |
            |-----------|------------|----------|-------------|
            | `start`   | date-time  | No       | Only return schedules that end on or after this time |
            | `end`     | date-time  | No       | Only return schedules that start on or before this time |

            Omit both parameters to return all schedules. \
            Each record includes denormalized `courseTitle` and `locationName` for display convenience.

            **Date-time format:** ISO 8601 — e.g. `2027-03-10T09:00:00`
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of schedules returned successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid date-time format in `start` or `end`",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<CourseScheduleDto>> listSchedules(
            @Parameter(description = "ISO 8601 date-time — include schedules ending at or after this time", example = "2027-03-01T00:00:00")
            @RequestParam(required = false) String start,
            @Parameter(description = "ISO 8601 date-time — include schedules starting at or before this time", example = "2027-03-31T23:59:59")
            @RequestParam(required = false) String end) {
        return ResponseEntity.ok(scheduleService.getSchedules(start, end));
    }

    @GetMapping("/{id}")
    @Operation(
        operationId = "getSchedule",
        summary = "Fetch a schedule by ID",
        description = "Retrieves the full record for a single course schedule by its numeric ID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Schedule found and returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No schedule exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseScheduleDto> getSchedule(
            @Parameter(description = "Numeric ID of the schedule", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.getSchedule(id));
    }

    @PostMapping
    @Operation(
        operationId = "createSchedule",
        summary = "Create a schedule (409 on time conflict)",
        description = """
            Books a course into a location for a specific time window and returns the persisted \
            entity with its generated `id`.

            **Required fields:** `courseId`, `locationId`, `startTime`, `endTime`

            **Optional fields:** `status` — one of `SCHEDULED`, `CANCELLED`, `COMPLETED` (default: `SCHEDULED`)

            **Conflict detection:** Two checks are performed automatically:
            - **Room conflict** — the location cannot be double-booked. If another schedule already \
            occupies the same location during any part of the requested window, `409 Conflict` is returned.
            - **Instructor conflict** — if the course has an assigned instructor, that instructor \
            cannot have two overlapping classes. `409 Conflict` is returned if a clash is detected.

            **Date-time format:** ISO 8601 — e.g. `2027-03-10T09:00:00`. `endTime` must be after `startTime`.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Schedule created — full record including generated `id` returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields, invalid date-time format, or `endTime` before `startTime`",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Referenced `courseId` or `locationId` does not exist",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Location or instructor is already booked during the requested time window",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseScheduleDto> createSchedule(@RequestBody CourseScheduleDto dto) {
        return ResponseEntity.status(201).body(scheduleService.createSchedule(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        operationId = "replaceSchedule",
        summary = "Replace a schedule (full update, 409 on conflict)",
        description = """
            Fully replaces an existing schedule. All fields are overwritten with the values provided — \
            omitted optional fields are set to `null`. Use `PATCH /{id}` if you only want to change \
            specific fields.

            Conflict detection (room and instructor) is re-evaluated against the new time window, \
            excluding the schedule being updated from the check.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Schedule replaced — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Missing required fields or invalid date-time values",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No schedule exists with the given ID, or referenced `courseId`/`locationId` does not exist",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Location or instructor is already booked during the new time window",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseScheduleDto> updateSchedule(
            @Parameter(description = "Numeric ID of the schedule to replace", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CourseScheduleDto dto) {
        return ResponseEntity.ok(scheduleService.updateSchedule(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        operationId = "updateSchedule",
        summary = "Update a schedule (partial, 409 on conflict)",
        description = """
            Partially updates a schedule. Only the fields present in the request body are changed — \
            omitted fields retain their current values. Use `PUT /{id}` for a full replacement.

            Conflict detection (room and instructor) is still applied against the resulting time window \
            after the patch is applied, excluding this schedule from the check.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Schedule updated — updated record returned"),
        @ApiResponse(responseCode = "400", description = "Validation failure on a provided field",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No schedule exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Location or instructor is already booked during the resulting time window",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CourseScheduleDto> patchSchedule(
            @Parameter(description = "Numeric ID of the schedule to update", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody CourseScheduleDto dto) {
        return ResponseEntity.ok(scheduleService.patchSchedule(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        operationId = "deleteSchedule",
        summary = "Delete a schedule",
        description = "Permanently removes a course schedule. This action is irreversible and frees the booked location slot."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Schedule deleted — no content returned"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No schedule exists with the given ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 req/min)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteSchedule(
            @Parameter(description = "Numeric ID of the schedule to delete", example = "1", required = true)
            @PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
