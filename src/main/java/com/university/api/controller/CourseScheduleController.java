package com.university.api.controller;

import com.university.api.dto.CourseScheduleDto;
import com.university.api.service.CourseScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "Course Schedules")
@SecurityRequirement(name = "bearerAuth")
public class CourseScheduleController {

    private final CourseScheduleService scheduleService;

    @GetMapping
    @Operation(
        summary = "List schedules; optionally filter by ISO 8601 window",
        description = """
            Returns all course schedules, optionally filtered to a time window.

            Both `start` and `end` are **ISO 8601 date-time strings** (e.g. `2024-09-01T00:00:00`).
            Omit both to return all schedules. Provide either or both to filter:

            | Parameter | Type          | Description |
            |-----------|---------------|-------------|
            | `start`   | date-time     | Include schedules ending on or after this time |
            | `end`     | date-time     | Include schedules starting on or before this time |

            Each schedule includes denormalized `courseTitle` and `locationName` for display convenience.
            """
    )
    public ResponseEntity<List<CourseScheduleDto>> listSchedules(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        return ResponseEntity.ok(scheduleService.getSchedules(start, end));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a schedule by ID",
        description = """
            Retrieves the full record for a single course schedule by its numeric ID.

            Returns `404 Not Found` if no schedule exists with the given ID.
            """
    )
    public ResponseEntity<CourseScheduleDto> getSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.getSchedule(id));
    }

    @PostMapping
    @Operation(
        summary = "Create a schedule; returns 409 on conflict",
        description = """
            Creates a new course schedule and returns the persisted entity with its generated `id`.

            **Required fields:** `courseId`, `locationId`, `startTime`, `endTime`

            **Optional fields:** `recurrenceRule` (iCal RRULE string, e.g. `FREQ=WEEKLY;BYDAY=MO,WE`), `status` (default: `SCHEDULED`)

            Returns `409 Conflict` if the specified location is already booked for any part of the requested time window.

            Times must be valid ISO 8601 date-time values and `endTime` must be after `startTime`.
            """
    )
    public ResponseEntity<CourseScheduleDto> createSchedule(@RequestBody CourseScheduleDto dto) {
        return ResponseEntity.status(201).body(scheduleService.createSchedule(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a schedule; returns 409 on conflict",
        description = """
            Replaces all fields of an existing schedule with the provided values (full update).

            Partial updates are not supported — omitted fields will be treated as `null`.

            Returns `404 Not Found` if no schedule exists with the given ID.

            Returns `409 Conflict` if the new time window overlaps with another booking at the same location
            (excluding the schedule being updated).
            """
    )
    public ResponseEntity<CourseScheduleDto> updateSchedule(@PathVariable Long id,
                                                             @RequestBody CourseScheduleDto dto) {
        return ResponseEntity.ok(scheduleService.updateSchedule(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Partially update a schedule",
        description = """
            Updates only the provided fields of an existing schedule. Omitted fields are left unchanged.

            Conflict detection still applies — if the resulting time window overlaps another booking
            at the same location, `409 Conflict` is returned.

            Returns `404 Not Found` if no schedule exists with the given ID.
            """
    )
    public ResponseEntity<CourseScheduleDto> patchSchedule(@PathVariable Long id,
                                                            @RequestBody CourseScheduleDto dto) {
        return ResponseEntity.ok(scheduleService.patchSchedule(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a schedule",
        description = """
            Permanently deletes a course schedule by ID.

            Returns `204 No Content` on success, `404 Not Found` if the schedule does not exist.
            """
    )
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
