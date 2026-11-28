package com.university.api.graphql;

import com.university.api.dto.*;
import com.university.api.model.*;
import com.university.api.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class MutationResolver {

    private final StudentService studentService;
    private final CourseService courseService;
    private final FacultyService facultyService;
    private final CourseScheduleService scheduleService;
    private final EnrollmentService enrollmentService;
    private final GradeService gradeService;

    // ── Students ──────────────────────────────────────────────────────────────

    @MutationMapping
    public StudentDto createStudent(@Argument Map<String, Object> input) {
        StudentDto dto = new StudentDto();
        dto.setFirstName((String) input.get("firstName"));
        dto.setLastName((String) input.get("lastName"));
        dto.setEmail((String) input.get("email"));
        dto.setStatus(parseEnum(input, "status", StudentStatus.class, StudentStatus.ACTIVE));
        dto.setMajor((String) input.get("major"));
        if (input.get("enrollmentYear") != null) dto.setEnrollmentYear((Integer) input.get("enrollmentYear"));
        return studentService.createStudent(dto);
    }

    @MutationMapping
    public StudentDto updateStudent(@Argument String id, @Argument Map<String, Object> input) {
        StudentDto dto = new StudentDto();
        dto.setFirstName((String) input.get("firstName"));
        dto.setLastName((String) input.get("lastName"));
        dto.setEmail((String) input.get("email"));
        dto.setStatus(parseEnum(input, "status", StudentStatus.class, StudentStatus.ACTIVE));
        dto.setMajor((String) input.get("major"));
        if (input.get("enrollmentYear") != null) dto.setEnrollmentYear((Integer) input.get("enrollmentYear"));
        return studentService.updateStudent(Long.parseLong(id), dto);
    }

    @MutationMapping
    public Boolean deleteStudent(@Argument String id) {
        studentService.deleteStudent(Long.parseLong(id));
        return true;
    }

    // ── Courses ───────────────────────────────────────────────────────────────

    @MutationMapping
    public CourseDto createCourse(@Argument Map<String, Object> input) {
        CourseDto dto = buildCourseDto(input);
        return courseService.createCourse(dto);
    }

    @MutationMapping
    public CourseDto updateCourse(@Argument String id, @Argument Map<String, Object> input) {
        return courseService.updateCourse(Long.parseLong(id), buildCourseDto(input));
    }

    @MutationMapping
    public Boolean deleteCourse(@Argument String id) {
        courseService.deleteCourse(Long.parseLong(id));
        return true;
    }

    // ── Faculty ───────────────────────────────────────────────────────────────

    @MutationMapping
    public FacultyDto createFaculty(@Argument Map<String, Object> input) {
        FacultyDto dto = buildFacultyDto(input);
        return facultyService.createFaculty(dto);
    }

    @MutationMapping
    public FacultyDto updateFaculty(@Argument String id, @Argument Map<String, Object> input) {
        return facultyService.updateFaculty(Long.parseLong(id), buildFacultyDto(input));
    }

    @MutationMapping
    public Boolean deleteFaculty(@Argument String id) {
        facultyService.deleteFaculty(Long.parseLong(id));
        return true;
    }

    // ── Schedules ─────────────────────────────────────────────────────────────

    @MutationMapping
    public CourseScheduleDto createSchedule(@Argument Map<String, Object> input) {
        CourseScheduleDto dto = new CourseScheduleDto();
        dto.setCourseId(Long.valueOf((String) input.get("courseId")));
        dto.setLocationId(Long.valueOf((String) input.get("locationId")));
        dto.setStartTime(LocalDateTime.parse((String) input.get("startTime")));
        dto.setEndTime(LocalDateTime.parse((String) input.get("endTime")));
        dto.setStatus(parseEnum(input, "status", ScheduleStatus.class, ScheduleStatus.SCHEDULED));
        return scheduleService.createSchedule(dto);
    }

    // ── Enrollments ───────────────────────────────────────────────────────────

    @MutationMapping
    public EnrollmentDto createEnrollment(@Argument Map<String, Object> input) {
        EnrollmentDto dto = new EnrollmentDto();
        dto.setStudentId(Long.valueOf((String) input.get("studentId")));
        dto.setCourseId(Long.valueOf((String) input.get("courseId")));
        dto.setStatus(parseEnum(input, "status", EnrollmentStatus.class, EnrollmentStatus.ENROLLED));
        return enrollmentService.createEnrollment(dto);
    }

    @MutationMapping
    public EnrollmentDto updateEnrollmentStatus(@Argument String id, @Argument String status) {
        return enrollmentService.updateEnrollmentStatus(Long.parseLong(id), EnrollmentStatus.valueOf(status));
    }

    // ── Grades ────────────────────────────────────────────────────────────────

    @MutationMapping
    public GradeDto assignGrade(@Argument String enrollmentId, @Argument Map<String, Object> input) {
        GradeDto dto = new GradeDto();
        dto.setLetterGrade(LetterGrade.valueOf((String) input.get("letterGrade")));
        dto.setRemarks((String) input.get("remarks"));
        return gradeService.assignGrade(Long.parseLong(enrollmentId), dto);
    }

    @MutationMapping
    public GradeDto updateGrade(@Argument String enrollmentId, @Argument Map<String, Object> input) {
        GradeDto dto = new GradeDto();
        if (input.get("letterGrade") != null) dto.setLetterGrade(LetterGrade.valueOf((String) input.get("letterGrade")));
        dto.setRemarks((String) input.get("remarks"));
        return gradeService.updateGrade(Long.parseLong(enrollmentId), dto);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private <E extends Enum<E>> E parseEnum(Map<String, Object> input, String key, Class<E> type, E defaultVal) {
        String val = (String) input.get(key);
        return val != null ? Enum.valueOf(type, val) : defaultVal;
    }

    private CourseDto buildCourseDto(Map<String, Object> input) {
        CourseDto dto = new CourseDto();
        dto.setCode((String) input.get("code"));
        dto.setTitle((String) input.get("title"));
        dto.setDescription((String) input.get("description"));
        dto.setCategory((String) input.get("category"));
        dto.setStatus(parseEnum(input, "status", CourseStatus.class, CourseStatus.ACTIVE));
        dto.setCredits((Integer) input.get("credits"));
        if (input.get("price") != null) dto.setPrice(new BigDecimal((String) input.get("price")));
        if (input.get("instructorId") != null) dto.setInstructorId(Long.valueOf((String) input.get("instructorId")));
        return dto;
    }

    private FacultyDto buildFacultyDto(Map<String, Object> input) {
        FacultyDto dto = new FacultyDto();
        dto.setFirstName((String) input.get("firstName"));
        dto.setLastName((String) input.get("lastName"));
        dto.setEmail((String) input.get("email"));
        dto.setDepartment((String) input.get("department"));
        dto.setTitle((String) input.get("title"));
        dto.setStatus(parseEnum(input, "status", FacultyStatus.class, FacultyStatus.ACTIVE));
        return dto;
    }
}
