package league.jardda.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
class BackendApplicationTests {

    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")
            .withInitScript("criacao_schema_e_tabelas.sql");

    static {
        postgres.start();
    }

    @Test
    void contextLoads() {
    }
}