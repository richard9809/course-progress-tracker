package com.courseprogress;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.MySQLContainer;

/**
 * Base for API tests: full app over real HTTP against real MySQL 8 (same Flyway migrations as production).
 * Seed tables (student, course, lesson) are never touched; mutable tables are emptied before every test,
 * so tests pass in any order.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class AbstractApiTest {

    // Singleton container: started once for the whole test JVM and shared by every test class. Spring caches the
    // application context across classes, so a per-class container would leave later classes pointing at a dead port.
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    static {
        MYSQL.start();
    }

    @Autowired
    protected TestRestTemplate http;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void resetMutableTables() {
        jdbc.update("DELETE FROM lesson_completion");
        jdbc.update("DELETE FROM enrollment");
    }
}
