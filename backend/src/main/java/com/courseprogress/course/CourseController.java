package com.courseprogress.course;

import com.courseprogress.course.CourseDetailService.CourseDetail;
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
    private final CourseDetailService courseDetail;

    public CourseController(CourseListService courseList, CourseDetailService courseDetail) {
        this.courseList = courseList;
        this.courseDetail = courseDetail;
    }

    @GetMapping
    public List<CourseSummary> list(@PathVariable long studentId) {
        return courseList.listFor(studentId);
    }

    @GetMapping("/{courseId}")
    public CourseDetail detail(@PathVariable long studentId, @PathVariable long courseId) {
        return courseDetail.detailFor(studentId, courseId);
    }
}
