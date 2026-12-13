package com.courseprogress.course;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByIdAsc();

    /** Counts only: Lessons in each Course and how many of them the Student has completed. No percentages here. */
    interface LessonCounts {
        Long getCourseId();

        Long getTotal();

        Long getCompleted();
    }

    @Query(nativeQuery = true, value = """
            SELECT c.id AS courseId, COUNT(l.id) AS total, COUNT(lc.id) AS completed
            FROM course c
            LEFT JOIN lesson l ON l.course_id = c.id
            LEFT JOIN lesson_completion lc ON lc.lesson_id = l.id AND lc.student_id = :studentId
            GROUP BY c.id
            """)
    List<LessonCounts> countLessonsByCourse(@Param("studentId") long studentId);
}
