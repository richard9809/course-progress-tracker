package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

class CompletionApiTest extends AbstractApiTest {

    @Autowired
    private JdbcTemplate jdbc;

    private void enroll(long studentId, long courseId) {
        jdbc.update("INSERT INTO enrollment (student_id, course_id) VALUES (?, ?)", studentId, courseId);
    }

    private ResponseEntity<Map> put(long studentId, long lessonId) {
        return http.exchange("/api/students/" + studentId + "/lessons/" + lessonId + "/completion",
                HttpMethod.PUT, null, Map.class);
    }

    private ResponseEntity<Map> delete(long studentId, long lessonId) {
        return http.exchange("/api/students/" + studentId + "/lessons/" + lessonId + "/completion",
                HttpMethod.DELETE, null, Map.class);
    }

    private static Map<String, Integer> progress(int completed, int total, int percent) {
        return Map.of("completed", completed, "total", total, "percent", percent);
    }

    @SuppressWarnings("unchecked")
    private List<Boolean> completedFlags(long studentId, long courseId) {
        var body = http.getForEntity("/api/students/" + studentId + "/courses/" + courseId, Map.class).getBody();
        return ((List<Map<String, Object>>) body.get("lessons")).stream()
                .map(l -> (Boolean) l.get("completed")).toList();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> listItem(long studentId, long courseId) {
        var courses = http.getForEntity("/api/students/" + studentId + "/courses", List.class).getBody();
        return ((List<Map<String, Object>>) courses).stream()
                .filter(c -> ((Number) c.get("id")).longValue() == courseId).findFirst().orElseThrow();
    }

    @Test
    void completingALessonReturnsCompletedTrueAndFreshProgress() {
        enroll(1, 1);

        var response = put(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("lessonId", 1).containsEntry("completed", true)
                .containsEntry("courseId", 1).containsEntry("progress", progress(1, 4, 25));
        assertThat(completedFlags(1, 1)).containsExactly(true, false, false, false);
        assertThat(listItem(1, 1)).containsEntry("progress", progress(1, 4, 25));
    }

    @Test
    void completingTwiceIsIdempotent() {
        enroll(1, 1);
        put(1, 1);

        var again = put(1, 1);

        assertThat(again.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(again.getBody()).containsEntry("completed", true).containsEntry("progress", progress(1, 4, 25));
    }

    @Test
    void unCompletingReturnsCompletedFalseAndFreshProgress() {
        enroll(1, 1);
        put(1, 1);
        put(1, 2);

        var response = delete(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("lessonId", 1).containsEntry("completed", false)
                .containsEntry("courseId", 1).containsEntry("progress", progress(1, 4, 25));
        assertThat(completedFlags(1, 1)).containsExactly(false, true, false, false);
    }

    @Test
    void unCompletingALessonThatIsNotCompleteIsIdempotent() {
        enroll(1, 1);

        var response = delete(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("completed", false).containsEntry("progress", progress(0, 4, 0));
        assertThat(delete(1, 1).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void progressRoundsDownAndIsOneHundredOnlyWhenEveryLessonIsDone() {
        enroll(1, 2);   // lessons 5-9
        assertThat(put(1, 5).getBody()).containsEntry("progress", progress(1, 5, 20));
        assertThat(put(1, 6).getBody()).containsEntry("progress", progress(2, 5, 40));
        assertThat(put(1, 7).getBody()).containsEntry("progress", progress(3, 5, 60));
        assertThat(put(1, 8).getBody()).containsEntry("progress", progress(4, 5, 80));
        assertThat(put(1, 9).getBody()).containsEntry("progress", progress(5, 5, 100));

        assertThat(delete(1, 9).getBody()).containsEntry("progress", progress(4, 5, 80));
    }

    @Test
    void completingALessonInACourseTheStudentIsNotEnrolledInIsAConflict() {
        var response = put(1, 5);   // lesson 5 belongs to course 2; student 1 is not enrolled

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).containsEntry("detail", "Student 1 is not enrolled in course 2");
    }

    @Test
    void enrollmentInAnotherCourseDoesNotAllowCompleting() {
        enroll(1, 1);

        assertThat(put(1, 5).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(delete(1, 5).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void aRejectedCompletionRecordsNothing() {
        assertThat(put(1, 5).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);   // rejected: not enrolled
        enroll(1, 2);

        assertThat(completedFlags(1, 2)).containsOnly(false);
    }

    @Test
    void studentsProgressIsIndependent() {
        enroll(1, 1);
        enroll(2, 1);

        put(2, 1);
        put(2, 2);

        assertThat(listItem(1, 1)).containsEntry("progress", progress(0, 4, 0));
        assertThat(listItem(2, 1)).containsEntry("progress", progress(2, 4, 50));
        assertThat(delete(1, 1).getBody()).containsEntry("progress", progress(0, 4, 0));
        assertThat(listItem(2, 1)).containsEntry("progress", progress(2, 4, 50));
    }

    @Test
    void concurrentDuplicateCompletionsBothSucceedAndCountOnce() {
        enroll(1, 1);

        var a = CompletableFuture.supplyAsync(() -> put(1, 1).getStatusCode());
        var b = CompletableFuture.supplyAsync(() -> put(1, 1).getStatusCode());

        assertThat(List.of(a.join(), b.join())).containsOnly(HttpStatus.OK);
        assertThat(listItem(1, 1)).containsEntry("progress", progress(1, 4, 25));
    }

    @Test
    void unknownStudentIsNotFound() {
        var response = put(999, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Student 999 not found");
        assertThat(delete(999, 1).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void unknownLessonIsNotFound() {
        var response = put(1, 999);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Lesson 999 not found");
        assertThat(delete(1, 999).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
