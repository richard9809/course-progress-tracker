package com.courseprogress.lesson;

import com.courseprogress.enrollment.EnrollmentRepository;
import com.courseprogress.error.ConflictException;
import com.courseprogress.error.NotFoundException;
import com.courseprogress.progress.Progress;
import com.courseprogress.student.StudentRepository;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class CompletionService {

    public record CompletionResult(long lessonId, boolean completed, long courseId, Progress progress) {
    }

    private final StudentRepository students;
    private final LessonRepository lessons;
    private final EnrollmentRepository enrollments;
    private final LessonCompletionRepository completions;

    public CompletionService(StudentRepository students, LessonRepository lessons, EnrollmentRepository enrollments,
            LessonCompletionRepository completions) {
        this.students = students;
        this.lessons = lessons;
        this.enrollments = enrollments;
        this.completions = completions;
    }

    /** Idempotent: completing an already-complete Lesson succeeds and changes nothing. */
    public CompletionResult complete(long studentId, long lessonId) {
        Lesson lesson = requireEnrolledLesson(studentId, lessonId);
        if (!completions.existsByStudentIdAndLessonId(studentId, lessonId)) {
            try {
                completions.saveAndFlush(new LessonCompletion(studentId, lessonId));
            } catch (DataIntegrityViolationException e) {
                // Only a concurrent request completing the same Lesson is benign (the unique constraint kept it to one
                // row). Any other integrity failure leaves no row behind, so it must not be reported as success.
                if (!completions.existsByStudentIdAndLessonId(studentId, lessonId)) {
                    throw e;
                }
            }
        }
        return result(studentId, lesson);
    }

    /** Idempotent: marking an incomplete Lesson incomplete succeeds and changes nothing. */
    public CompletionResult uncomplete(long studentId, long lessonId) {
        Lesson lesson = requireEnrolledLesson(studentId, lessonId);
        completions.deleteByStudentAndLesson(studentId, lessonId);
        return result(studentId, lesson);
    }

    private Lesson requireEnrolledLesson(long studentId, long lessonId) {
        if (!students.existsById(studentId)) {
            throw new NotFoundException("Student " + studentId + " not found");
        }
        Lesson lesson = lessons.findById(lessonId)
                .orElseThrow(() -> new NotFoundException("Lesson " + lessonId + " not found"));
        long courseId = lesson.getCourseId();
        if (!enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("Student " + studentId + " is not enrolled in course " + courseId);
        }
        return lesson;
    }

    /** Reports what the database holds after the write, so a response never disagrees with a racing request. */
    private CompletionResult result(long studentId, Lesson lesson) {
        long courseId = lesson.getCourseId();
        Set<Long> completedIds = completions.findCompletedLessonIds(studentId, courseId);
        int total = lessons.countByCourseId(courseId);
        return new CompletionResult(lesson.getId(), completedIds.contains(lesson.getId()), courseId,
                Progress.of(completedIds.size(), total));
    }
}
