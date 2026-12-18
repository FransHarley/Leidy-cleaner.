package br.com.leidycleaner.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import br.com.leidycleaner.auth.service.LoginAttemptService;
import br.com.leidycleaner.core.exception.BusinessException;

class LoginAttemptServiceTest {

    private static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    @Test
    void bloqueiaAposCincoFalhasELiberaDepoisDoPrazo() {
        MutableClock clock = new MutableClock();
        LoginAttemptService service = newService(clock);

        for (int i = 0; i < 4; i++) {
            service.registrarFalha("a@example.com");
        }
        assertThatCode(() -> service.verificarNaoBloqueado("a@example.com")).doesNotThrowAnyException();

        service.registrarFalha("a@example.com");
        assertThatThrownBy(() -> service.verificarNaoBloqueado("a@example.com"))
                .isInstanceOf(BusinessException.class);
        assertThatCode(() -> service.verificarNaoBloqueado("outro@example.com")).doesNotThrowAnyException();

        clock.now = clock.now.plus(Duration.ofMinutes(16));
        assertThatCode(() -> service.verificarNaoBloqueado("a@example.com")).doesNotThrowAnyException();
    }

    @Test
    void sucessoZeraContagemDeFalhas() {
        LoginAttemptService service = newService(new MutableClock());

        for (int i = 0; i < 4; i++) {
            service.registrarFalha("b@example.com");
        }
        service.registrarSucesso("b@example.com");
        service.registrarFalha("b@example.com");

        assertThatCode(() -> service.verificarNaoBloqueado("b@example.com")).doesNotThrowAnyException();
    }

    private LoginAttemptService newService(Clock clock) {
        try {
            var constructor = LoginAttemptService.class.getDeclaredConstructor(Clock.class);
            constructor.setAccessible(true);
            return constructor.newInstance(clock);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
