package com.courseprogress.course;

import com.courseprogress.enrollment.EnrollmentRepository;
import com.courseprogress.error.ConflictException;
import com.courseprogress.error.NotFoundException;
import com.courseprogress.lesson.LessonCompletionRepository;
import com.courseprogress.lesson.LessonRepository;
import com.courseprogress.progress.Progress;
import com.courseprogress.student.StudentRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CourseDetailService {

    public record LessonView(long id, String title, int position, boolean completed) {
    }

    public record CourseDetail(long id, String title, List<LessonView> lessons, Progress progress) {
    }

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final LessonRepository lessons;
    private final LessonCompletionRepository completions;

    public CourseDetailService(StudentRepository students, CourseRepository courses, EnrollmentRepository enrollments,
            LessonRepository lessons, LessonCompletionRepository completions) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
        this.lessons = lessons;
        this.completions = completions;
    }

    public CourseDetail detailFor(long studentId, long courseId) {
        if (!students.existsById(studentId)) {
            throw new NotFoundException("Student " + studentId + " not found");
        }
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course " + courseId + " not found"));
        if (!enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("Student " + studentId + " is not enrolled in course " + courseId);
        }

        Set<Long> completedIds = completions.findCompletedLessonIds(studentId, courseId);
        List<LessonView> views = lessons.findByCourseIdOrderByPositionAsc(courseId).stream()
                .map(l -> new LessonView(l.getId(), l.getTitle(), l.getPosition(), completedIds.contains(l.getId())))
                .toList();
        int completed = (int) views.stream().filter(LessonView::completed).count();
        return new CourseDetail(course.getId(), course.getTitle(), views, Progress.of(completed, views.size()));
    }
}
