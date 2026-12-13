package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

class CourseDetailApiTest extends AbstractApiTest {

    @Autowired
    private JdbcTemplate jdbc;

    private void enroll(long studentId, long courseId) {
        jdbc.update("INSERT INTO enrollment (student_id, course_id) VALUES (?, ?)", studentId, courseId);
    }

    private void complete(long studentId, long lessonId) {
        jdbc.update("INSERT INTO lesson_completion (student_id, lesson_id) VALUES (?, ?)", studentId, lessonId);
    }

    private org.springframework.http.ResponseEntity<Map> get(long studentId, long courseId) {
        return http.getForEntity("/api/students/" + studentId + "/courses/" + courseId, Map.class);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> lessonsOf(Map<?, ?> body) {
        return (List<Map<String, Object>>) body.get("lessons");
    }

    @Test
    void showsLessonsInOrderWithCompletedFlagsAndProgress() {
        enroll(1, 1);
        complete(1, 1);
        complete(1, 3);

        var response = get(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("id", 1).containsEntry("title", "Intro to Java")
                .containsEntry("progress", Map.of("completed", 2, "total", 4, "percent", 50));
        assertThat(lessonsOf(response.getBody()))
                .extracting(l -> l.get("title"), l -> l.get("position"), l -> l.get("completed"))
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Variables and Types", 1, true),
                        org.assertj.core.groups.Tuple.tuple("Control Flow", 2, false),
                        org.assertj.core.groups.Tuple.tuple("Classes and Objects", 3, true),
                        org.assertj.core.groups.Tuple.tuple("Collections", 4, false));
        assertThat(lessonsOf(response.getBody()).get(0)).containsEntry("id", 1);
    }

    @Test
    void ordersLessonsByPositionNotById() {
        jdbc.update("INSERT INTO course (id, title) VALUES (100, 'Reverse order')");
        jdbc.update("INSERT INTO lesson (id, course_id, title, position) VALUES (100, 100, 'Second', 2), (101, 100, 'First', 1)");
        try {
            enroll(1, 100);

            var lessons = lessonsOf(get(1, 100).getBody());

            assertThat(lessons).extracting(l -> l.get("title")).containsExactly("First", "Second");
        } finally {
            jdbc.update("DELETE FROM enrollment WHERE course_id = 100");
            jdbc.update("DELETE FROM lesson WHERE course_id = 100");
            jdbc.update("DELETE FROM course WHERE id = 100");
        }
    }

    @Test
    void doesNotShowAnotherStudentsCompletions() {
        enroll(1, 1);
        enroll(2, 1);
        complete(2, 1);
        complete(2, 2);

        var response = get(1, 1);

        assertThat(lessonsOf(response.getBody())).allSatisfy(l -> assertThat(l).containsEntry("completed", false));
        assertThat(response.getBody()).containsEntry("progress", Map.of("completed", 0, "total", 4, "percent", 0));
    }

    @Test
    void aCourseWithNoLessonsShowsAnEmptyListAndZeroPercent() {
        enroll(1, 3);

        var response = get(1, 3);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(lessonsOf(response.getBody())).isEmpty();
        assertThat(response.getBody()).containsEntry("progress", Map.of("completed", 0, "total", 0, "percent", 0));
    }

    @Test
    void notEnrolledIsAConflictWithAReadableMessage() {
        var response = get(1, 2);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).containsEntry("detail", "Student 1 is not enrolled in course 2");
    }

    @Test
    void enrollmentOfAnotherStudentDoesNotGrantAccess() {
        enroll(2, 2);

        assertThat(get(1, 2).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void unknownStudentIsNotFound() {
        var response = get(999, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Student 999 not found");
    }

    @Test
    void unknownCourseIsNotFound() {
        var response = get(1, 999);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Course 999 not found");
    }
}
