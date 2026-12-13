package com.courseprogress.enrollment;

import com.courseprogress.course.CourseListService.CourseSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/students/{studentId}/enrollments")
public class EnrollmentController {

    public record EnrollRequest(Long courseId) {
    }

    private final EnrollmentService enrollments;

    public EnrollmentController(EnrollmentService enrollments) {
        this.enrollments = enrollments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseSummary enroll(@PathVariable long studentId, @RequestBody EnrollRequest request) {
        if (request.courseId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "courseId is required");
        }
        return enrollments.enroll(studentId, request.courseId());
    }
}
