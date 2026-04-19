package com.project;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test — verifies that the Spring application context loads with the full
 * configuration. A stable 32+ character JWT secret is provided via @TestPropertySource
 * so the test does not depend on environment variables.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "app.jwt.secret=test_test_test_test_test_test_test_test_test_32",
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class ProjectRestApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
