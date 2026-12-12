package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

class StudentsApiTest extends AbstractApiTest {

    @Test
    void listsSeededStudents() {
        var response = http.exchange("/api/students", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .extracting(s -> s.get("id"), s -> s.get("name"))
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "Alice"),
                        org.assertj.core.groups.Tuple.tuple(2, "Bob"),
                        org.assertj.core.groups.Tuple.tuple(3, "Carol"));
    }

    @Test
    void errorsAreProblemDetails() {
        var response = http.getForEntity("/api/does-not-exist", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getContentType())
                .isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).containsEntry("status", 404);
    }
}
