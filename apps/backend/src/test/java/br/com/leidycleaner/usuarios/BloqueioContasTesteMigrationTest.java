package br.com.leidycleaner.usuarios;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
class BloqueioContasTesteMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Rolls back so the shared in-memory DB keeps the seeded test admin active for other tests.
    @Test
    @Transactional
    void migrationV34BloqueiaApenasContasLocais() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO usuarios (nome_completo, email, telefone, senha_hash, tipo_usuario, status_conta, email_verificado, telefone_verificado)
                VALUES ('Conta Local', 'v34.local@leidycleaner.local', '+5500000000001', 'x', 'CLIENTE', 'ATIVA', TRUE, TRUE),
                       ('Conta Real', 'v34.real@example.com', '+5500000000002', 'x', 'CLIENTE', 'ATIVA', TRUE, TRUE)
                """);

        String sql = new String(
                getClass().getResourceAsStream("/db/migration/V34__block_local_test_accounts.sql").readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        jdbcTemplate.execute(sql);

        assertThat(status("v34.local@leidycleaner.local")).isEqualTo("BLOQUEADA");
        assertThat(status("v34.real@example.com")).isEqualTo("ATIVA");
    }

    private String status(String email) {
        return jdbcTemplate.queryForObject("SELECT status_conta FROM usuarios WHERE email = ?", String.class, email);
    }
}
