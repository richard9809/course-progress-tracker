package com.courseprogress.course;

import com.courseprogress.course.CourseRepository.LessonCounts;
import com.courseprogress.enrollment.EnrollmentRepository;
import com.courseprogress.error.NotFoundException;
import com.courseprogress.progress.Progress;
import com.courseprogress.student.StudentRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CourseListService {

    /** progress is null when the Student is not enrolled. */
    public record CourseSummary(long id, String title, boolean enrolled, Progress progress) {
    }

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public CourseListService(StudentRepository students, CourseRepository courses, EnrollmentRepository enrollments) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    /** Three queries however many Courses exist: courses, the Student's enrollments, one counts aggregate. */
    public List<CourseSummary> listFor(long studentId) {
        if (!students.existsById(studentId)) {
            throw new NotFoundException("Student " + studentId + " not found");
        }
        Set<Long> enrolledIn = enrollments.findCourseIdsByStudentId(studentId);
        Map<Long, LessonCounts> counts = courses.countLessonsByCourse(studentId).stream()
                .collect(Collectors.toMap(LessonCounts::getCourseId, Function.identity()));

        return courses.findAllByOrderByIdAsc().stream()
                .map(course -> {
                    boolean enrolled = enrolledIn.contains(course.getId());
                    Progress progress = null;
                    if (enrolled) {
                        LessonCounts c = counts.get(course.getId());
                        progress = Progress.of(c.getCompleted().intValue(), c.getTotal().intValue());
                    }
                    return new CourseSummary(course.getId(), course.getTitle(), enrolled, progress);
                })
                .toList();
    }
}
