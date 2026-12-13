package com.courseprogress;

import static org.assertj.core.api.Assertions.assertThat;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class CourseListQueryCountApiTest extends AbstractApiTest {

    @Autowired
    private SessionFactory sessionFactory;

    @Autowired
    private JdbcTemplate jdbc;

    private long statementsForOneCourseListRequest() {
        var statistics = sessionFactory.getStatistics();
        statistics.clear();
        http.getForEntity("/api/students/1/courses", String.class);
        return statistics.getPrepareStatementCount();
    }

    @Test
    void courseListUsesTheSameNumberOfQueriesNoMatterHowManyCoursesExist() {
        long withThreeCourses = statementsForOneCourseListRequest();
        try {
            for (int i = 0; i < 20; i++) {
                jdbc.update("INSERT INTO course (id, title) VALUES (?, ?)", 200 + i, "Extra " + i);
                jdbc.update("INSERT INTO lesson (course_id, title, position) VALUES (?, 'L', 1)", 200 + i);
                jdbc.update("INSERT INTO enrollment (student_id, course_id) VALUES (1, ?)", 200 + i);
            }

            assertThat(statementsForOneCourseListRequest()).isEqualTo(withThreeCourses);
        } finally {
            jdbc.update("DELETE FROM enrollment WHERE course_id >= 200");
            jdbc.update("DELETE FROM lesson WHERE course_id >= 200");
            jdbc.update("DELETE FROM course WHERE id >= 200");
        }
    }
}
