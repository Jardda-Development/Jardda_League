package league.jardda.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Import(RoleTransactionManagerTest.Auxiliar.class)
class RoleTransactionManagerTest {
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withInitScript("criacao_schema_e_tabelas.sql");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void conectarComoApiUser(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", () -> "api_user");
        registry.add("spring.datasource.password", () -> "test");
    }

    @Autowired Auxiliar auxiliar;
    @Autowired
    JdbcTemplate jdbc;

    static class Auxiliar {
        private final JdbcTemplate jdbc;
        Auxiliar(JdbcTemplate jdbc) { this.jdbc = jdbc; }

        @Transactional(readOnly = true)
        public String roleEmLeitura() {
            return jdbc.queryForObject("SELECT current_user", String.class);
        }

        @Transactional
        public String roleEmEscrita() {
            return jdbc.queryForObject("SELECT current_user", String.class);
        }

        @Transactional
        public void inserirComoNormalUser() {
            jdbc.execute("SET LOCAL ROLE normal_user"); // admin -> normal_user, dentro da transação
            jdbc.update("INSERT INTO jardda_league.pais(nome_pais, sigla) VALUES ('Teste','TST')");
        }

        @Transactional
        public void inserirEmEscrita() {
            jdbc.update("INSERT INTO jardda_league.pais(nome_pais, sigla) VALUES ('Teste','TST')");
        }
    }

    @Test
    void transacaoReadOnlyUsaNormalUser() {
        assertThat(auxiliar.roleEmLeitura()).isEqualTo("normal_user");
    }

    @Test
    void transacaoDeEscritaUsaAdmin() {
        assertThat(auxiliar.roleEmEscrita()).isEqualTo("admin");
    }

    @Test
    void normalUserNaoConsegueEscrever() {
        assertThatThrownBy(() -> auxiliar.inserirComoNormalUser())
                .rootCause()
                .hasMessageContaining("permission denied");
    }

    @Test
    void adminConsegueEscrever() {
        assertThatCode(() -> auxiliar.inserirEmEscrita()).doesNotThrowAnyException();
    }

    @Test
    void semTransacaoOApiUserNaoAcessaNada() {
        assertThatThrownBy(() -> jdbc.queryForObject(
                "SELECT count(*) FROM jardda_league.pais", Integer.class))
                .rootCause()
                .hasMessageContaining("permission denied");
    }
}