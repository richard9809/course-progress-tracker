package com.courseprogress.lesson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class LessonCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "lesson_id")
    private Long lessonId;

    protected LessonCompletion() {
    }

    public LessonCompletion(Long studentId, Long lessonId) {
        this.studentId = studentId;
        this.lessonId = lessonId;
    }
}
