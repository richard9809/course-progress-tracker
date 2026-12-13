package com.courseprogress.enrollment;

import com.courseprogress.course.Course;
import com.courseprogress.course.CourseListService.CourseSummary;
import com.courseprogress.course.CourseRepository;
import com.courseprogress.error.ConflictException;
import com.courseprogress.error.NotFoundException;
import com.courseprogress.progress.Progress;
import com.courseprogress.student.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public EnrollmentService(StudentRepository students, CourseRepository courses, EnrollmentRepository enrollments) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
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
        int total = courses.countLessonsByCourse(studentId).stream()
                .filter(c -> c.getCourseId().equals(courseId))
                .mapToInt(c -> c.getTotal().intValue())
                .findFirst().orElse(0);
        return new CourseSummary(courseId, course.getTitle(), true, Progress.of(0, total));
    }
}
