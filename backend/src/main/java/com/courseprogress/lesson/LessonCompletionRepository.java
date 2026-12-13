package com.courseprogress.lesson;

import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonCompletionRepository extends JpaRepository<LessonCompletion, Long> {

    /** Ids of the Lessons in the given Course that the Student has completed. */
    @Query("""
            select lc.lessonId from LessonCompletion lc
            where lc.studentId = :studentId
              and lc.lessonId in (select l.id from Lesson l where l.courseId = :courseId)
            """)
    Set<Long> findCompletedLessonIds(@Param("studentId") long studentId, @Param("courseId") long courseId);
}
