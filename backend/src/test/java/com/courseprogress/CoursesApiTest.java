package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

class CoursesApiTest extends AbstractApiTest {

    @Autowired
    private JdbcTemplate jdbc;

    private List<Map<String, Object>> courseListFor(long studentId) {
        var response = http.exchange("/api/students/" + studentId + "/courses", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private void enroll(long studentId, long courseId) {
        jdbc.update("INSERT INTO enrollment (student_id, course_id) VALUES (?, ?)", studentId, courseId);
    }

    private void complete(long studentId, long lessonId) {
        jdbc.update("INSERT INTO lesson_completion (student_id, lesson_id) VALUES (?, ?)", studentId, lessonId);
    }

    @Test
    void listsEveryCourseAsNotEnrolledWithNoProgressForAFreshStudent() {
        var courses = courseListFor(1);

        assertThat(courses).extracting(c -> c.get("id"), c -> c.get("title"), c -> c.get("enrolled"))
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "Intro to Java", false),
                        org.assertj.core.groups.Tuple.tuple(2, "Spring Boot Basics", false),
                        org.assertj.core.groups.Tuple.tuple(3, "Coming Soon: Advanced Topics", false));
        assertThat(courses).allSatisfy(c -> assertThat(c.get("progress")).isNull());
    }

    @Test
    void enrolledCoursesShowProgressAndOthersShowNone() {
        enroll(1, 1);   // Intro to Java: 4 lessons (ids 1-4)
        enroll(1, 3);   // Advanced Topics: 0 lessons
        complete(1, 1);
        complete(1, 2);

        var courses = courseListFor(1);

        assertThat(courses.get(0)).containsEntry("enrolled", true)
                .containsEntry("progress", Map.of("completed", 2, "total", 4, "percent", 50));
        assertThat(courses.get(1)).containsEntry("enrolled", false);
        assertThat(courses.get(1).get("progress")).isNull();
        assertThat(courses.get(2)).containsEntry("enrolled", true)
                .containsEntry("progress", Map.of("completed", 0, "total", 0, "percent", 0));
    }

    @Test
    void progressRoundsDownAndIsOneHundredOnlyWhenEveryLessonIsDone() {
        enroll(1, 2);   // Spring Boot Basics: 5 lessons (ids 5-9)
        complete(1, 5);
        assertThat(courseListFor(1).get(1)).containsEntry("progress",
                Map.of("completed", 1, "total", 5, "percent", 20));

        complete(1, 6);
        complete(1, 7);
        complete(1, 8);
        assertThat(courseListFor(1).get(1)).containsEntry("progress",
                Map.of("completed", 4, "total", 5, "percent", 80));

        complete(1, 9);
        assertThat(courseListFor(1).get(1)).containsEntry("progress",
                Map.of("completed", 5, "total", 5, "percent", 100));
    }

    @Test
    void studentsProgressIsIndependent() {
        enroll(1, 1);
        enroll(2, 1);
        complete(1, 1);
        complete(1, 2);
        complete(2, 3);

        assertThat(courseListFor(1).get(0)).containsEntry("progress",
                Map.of("completed", 2, "total", 4, "percent", 50));
        assertThat(courseListFor(2).get(0)).containsEntry("progress",
                Map.of("completed", 1, "total", 4, "percent", 25));
        assertThat(courseListFor(3).get(0)).containsEntry("enrolled", false);
    }

    @Test
    void unknownStudentIsNotFound() {
        var response = http.getForEntity("/api/students/999/courses", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).containsEntry("detail", "Student 999 not found");
    }
}
