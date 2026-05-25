package br.com.maranatha.infrastructure;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public abstract class BaseIntegrationTest {

    @SuppressWarnings("resource")
    protected static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("maranatha_test")
                    .withUsername("test")
                    .withPassword("test");

    protected static final MinIOContainer minio =
            new MinIOContainer("minio/minio:RELEASE.2023-09-04T19-57-37Z")
                    .withUserName("minio_user")
                    .withPassword("minio_password");

    static {
        postgres.start();
        minio.start();

        try {
            minio.execInContainer("mkdir", "-p", "/data/maranatha-storage");
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bucket in test MinIO", e);
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Postgres
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.flyway.url", postgres::getJdbcUrl);

        // MinIO
        registry.add("minio.url", minio::getS3URL);
        registry.add("minio.access-key", minio::getUserName);
        registry.add("minio.secret-key", minio::getPassword);
        registry.add("minio.bucket-name", () -> "maranatha-storage");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SuppressWarnings("SqlWithoutWhere")
    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("DELETE FROM email_logs");
        jdbcTemplate.execute("DELETE FROM billings");
        jdbcTemplate.execute("DELETE FROM registrations");
        jdbcTemplate.execute("DELETE FROM photos");
        jdbcTemplate.execute("DELETE FROM albums");
        jdbcTemplate.execute("DELETE FROM culto_setlists");
        jdbcTemplate.execute("DELETE FROM prayer_requests");
        jdbcTemplate.execute("DELETE FROM refresh_tokens");
        jdbcTemplate.execute("DELETE FROM notices");
        jdbcTemplate.execute("DELETE FROM event_tickets");
        jdbcTemplate.execute("DELETE FROM events");
        jdbcTemplate.execute("DELETE FROM songs");
        jdbcTemplate.execute("DELETE FROM cultos");
        jdbcTemplate.execute("DELETE FROM ministry_members");
        jdbcTemplate.execute("DELETE FROM ministries");
        jdbcTemplate.execute("DELETE FROM users");
    }
}
