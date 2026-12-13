package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

class EnrollmentApiTest extends AbstractApiTest {

    private ResponseEntity<Map> enroll(long studentId, Object courseId) {
        var body = courseId == null ? Map.of() : Map.of("courseId", courseId);
        return http.postForEntity("/api/students/" + studentId + "/enrollments", body, Map.class);
    }

    private List<Map<String, Object>> courseListFor(long studentId) {
        return http.exchange("/api/students/" + studentId + "/courses", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();
    }

    @Test
    void enrollingCreatesAnEnrollmentWithZeroProgress() {
        var response = enroll(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsEntry("id", 1).containsEntry("enrolled", true)
                .containsEntry("progress", Map.of("completed", 0, "total", 4, "percent", 0));
        assertThat(courseListFor(1).get(0)).containsEntry("enrolled", true)
                .containsEntry("progress", Map.of("completed", 0, "total", 4, "percent", 0));
    }

    @Test
    void enrollingInACourseWithNoLessonsShowsZeroPercent() {
        var response = enroll(1, 3);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsEntry("progress", Map.of("completed", 0, "total", 0, "percent", 0));
    }

    @Test
    void enrollmentBelongsToOneStudentOnly() {
        assertThat(enroll(1, 1).getStatusCode()).isEqualTo(HttpStatus.CREATED);

        assertThat(courseListFor(2).get(0)).containsEntry("enrolled", false);
        assertThat(courseListFor(1).get(1)).containsEntry("enrolled", false);
    }

    @Test
    void enrollingTwiceIsAConflictWithAReadableMessage() {
        enroll(1, 2);

        var second = enroll(1, 2);

        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(second.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(second.getBody()).containsEntry("detail", "Student 1 is already enrolled in course 2");
        assertThat(courseListFor(1).get(1)).containsEntry("enrolled", true);
    }

    @Test
    void concurrentDuplicateEnrollmentsYieldExactlyOneCreated() {
        var a = CompletableFuture.supplyAsync(() -> enroll(2, 1).getStatusCode());
        var b = CompletableFuture.supplyAsync(() -> enroll(2, 1).getStatusCode());

        assertThat(List.of(a.join(), b.join())).containsExactlyInAnyOrder(HttpStatus.CREATED, HttpStatus.CONFLICT);
    }

    @Test
    void unknownStudentIsNotFound() {
        var response = enroll(999, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Student 999 not found");
    }

    @Test
    void unknownCourseIsNotFound() {
        var response = enroll(1, 999);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "Course 999 not found");
    }

    @Test
    void missingCourseIdIsABadRequest() {
        var response = enroll(1, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("detail", "courseId is required");
    }
}
