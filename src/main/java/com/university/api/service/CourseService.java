package com.university.api.service;

import com.university.api.dto.CourseDto;
import com.university.api.dto.PageResponse;
import com.university.api.model.Course;
import com.university.api.model.CourseStatus;
import com.university.api.repository.CourseRepository;
import com.university.api.repository.FacultyRepository;
import com.university.api.util.CursorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final CursorUtil cursorUtil;

    public PageResponse<CourseDto> getCourses(String after, int limit) {
        List<Course> courses;
        if (after == null || after.isBlank()) {
            courses = courseRepository.findFirstPage(PageRequest.of(0, limit + 1));
        } else {
            long afterId = cursorUtil.decode(after);
            courses = courseRepository.findPageAfter(afterId, PageRequest.of(0, limit + 1));
        }

        boolean hasMore = courses.size() > limit;
        if (hasMore) courses = courses.subList(0, limit);

        String nextCursor = hasMore ? cursorUtil.encode(courses.get(courses.size() - 1).getId()) : null;

        return PageResponse.<CourseDto>builder()
                .data(courses.stream().map(this::toDto).collect(Collectors.toList()))
                .nextCursor(nextCursor)
                .hasMore(hasMore)
                .count(courses.size())
                .build();
    }

    public CourseDto getCourse(Long id) {
        return courseRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Course", id));
    }

    public CourseDto createCourse(CourseDto dto) {
        Course course = new Course();
        course.setCode(dto.getCode());
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setCategory(dto.getCategory());
        course.setStatus(dto.getStatus() != null ? dto.getStatus() : CourseStatus.ACTIVE);
        course.setCredits(dto.getCredits());
        course.setPrice(dto.getPrice());
        if (dto.getInstructorId() != null) {
            facultyRepository.findById(dto.getInstructorId()).ifPresent(course::setInstructor);
        }
        return toDto(courseRepository.save(course));
    }

    public CourseDto updateCourse(Long id, CourseDto dto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Course", id));
        course.setCode(dto.getCode());
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setCategory(dto.getCategory());
        course.setStatus(dto.getStatus() != null ? dto.getStatus() : course.getStatus());
        course.setCredits(dto.getCredits());
        course.setPrice(dto.getPrice());
        if (dto.getInstructorId() != null) {
            facultyRepository.findById(dto.getInstructorId()).ifPresent(course::setInstructor);
        }
        return toDto(courseRepository.save(course));
    }

    public CourseDto patchCourse(Long id, CourseDto dto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new com.university.api.exception.ResourceNotFoundException("Course", id));
        if (dto.getCode() != null)        course.setCode(dto.getCode());
        if (dto.getTitle() != null)       course.setTitle(dto.getTitle());
        if (dto.getDescription() != null) course.setDescription(dto.getDescription());
        if (dto.getCategory() != null)    course.setCategory(dto.getCategory());
        if (dto.getStatus() != null)      course.setStatus(dto.getStatus());
        if (dto.getCredits() != null)     course.setCredits(dto.getCredits());
        if (dto.getPrice() != null)       course.setPrice(dto.getPrice());
        if (dto.getInstructorId() != null) {
            facultyRepository.findById(dto.getInstructorId()).ifPresent(course::setInstructor);
        }
        return toDto(courseRepository.save(course));
    }

    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new com.university.api.exception.ResourceNotFoundException("Course", id);
        }
        courseRepository.deleteById(id);
    }

    public List<CourseDto> getCoursesFiltered(CourseStatus status, String category, Long instructorId) {
        if (status != null && category != null) {
            return courseRepository.findByCategoryAndStatus(category, status).stream().map(this::toDto).collect(Collectors.toList());
        } else if (status != null) {
            return courseRepository.findByStatus(status).stream().map(this::toDto).collect(Collectors.toList());
        } else if (category != null) {
            return courseRepository.findByCategory(category).stream().map(this::toDto).collect(Collectors.toList());
        } else if (instructorId != null) {
            return courseRepository.findByInstructorId(instructorId).stream().map(this::toDto).collect(Collectors.toList());
        }
        return getAllCourses();
    }

    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private CourseDto toDto(Course c) {
        return CourseDto.builder()
                .id(c.getId())
                .code(c.getCode())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .status(c.getStatus())
                .credits(c.getCredits())
                .price(c.getPrice())
                .instructorId(c.getInstructor() != null ? c.getInstructor().getId() : null)
                .instructorName(c.getInstructor() != null
                        ? c.getInstructor().getFirstName() + " " + c.getInstructor().getLastName() : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
