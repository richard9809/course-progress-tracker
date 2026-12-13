package com.courseprogress.enrollment;

import com.courseprogress.course.Course;
import com.courseprogress.course.CourseListService.CourseSummary;
import com.courseprogress.course.CourseRepository;
import com.courseprogress.error.ConflictException;
import com.courseprogress.error.NotFoundException;
import com.courseprogress.lesson.LessonRepository;
import com.courseprogress.progress.Progress;
import com.courseprogress.student.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final LessonRepository lessons;

    public EnrollmentService(StudentRepository students, CourseRepository courses, EnrollmentRepository enrollments,
            LessonRepository lessons) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
        this.lessons = lessons;
    }

    /** Returns the Course as the Student now sees it in the course list: enrolled, nothing completed yet. */
    public CourseSummary enroll(long studentId, long courseId) {
        if (!students.existsById(studentId)) {
            throw new NotFoundException("Student " + studentId + " not found");
        }
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course " + courseId + " not found"));
        String alreadyEnrolled = "Student " + studentId + " is already enrolled in course " + courseId;

        if (enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException(alreadyEnrolled);
        }
        try {
            enrollments.saveAndFlush(new Enrollment(studentId, courseId));
        } catch (DataIntegrityViolationException e) {
            // A concurrent request won the race; the unique (student, course) constraint is the real guard.
            throw new ConflictException(alreadyEnrolled);
        }
        return new CourseSummary(courseId, course.getTitle(), true, Progress.of(0, lessons.countByCourseId(courseId)));
    }
}
