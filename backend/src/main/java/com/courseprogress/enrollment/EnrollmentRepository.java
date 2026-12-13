package com.courseprogress.enrollment;

import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("select e.courseId from Enrollment e where e.studentId = :studentId")
    Set<Long> findCourseIdsByStudentId(@Param("studentId") long studentId);
}
