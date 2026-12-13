package com.courseprogress.course;

import com.courseprogress.course.CourseListService.CourseSummary;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/courses")
public class CourseController {

    private final CourseListService courseList;

    public CourseController(CourseListService courseList) {
        this.courseList = courseList;
    }

    @GetMapping
    public List<CourseSummary> list(@PathVariable long studentId) {
        return courseList.listFor(studentId);
    }
}
