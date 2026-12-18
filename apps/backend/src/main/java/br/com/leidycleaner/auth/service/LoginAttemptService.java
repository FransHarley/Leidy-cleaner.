package br.com.leidycleaner.auth.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.com.leidycleaner.core.exception.BusinessException;

/**
 * Temporary lockout after repeated failed logins, keyed by email. State is kept in memory
 * (single replica); it resets when the service restarts.
 */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final Clock clock;
    private final ConcurrentHashMap<String, Attempt> attempts = new ConcurrentHashMap<>();

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public void verificarNaoBloqueado(String email) {
        Attempt attempt = attempts.get(email);
        if (attempt == null) {
            return;
        }
        Instant now = clock.instant();
        if (attempt.lockedUntil != null && now.isBefore(attempt.lockedUntil)) {
            throw new BusinessException(
                    "LOGIN_TEMPORARILY_LOCKED",
                    "Muitas tentativas de login. Tente novamente em alguns minutos.",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    public void registrarFalha(String email) {
        Instant now = clock.instant();
        attempts.compute(email, (key, current) -> {
            Attempt attempt = current;
            if (attempt == null || (attempt.lockedUntil != null && !now.isBefore(attempt.lockedUntil))) {
                attempt = new Attempt();
            }
            attempt.failures++;
            if (attempt.failures >= MAX_FAILURES) {
                attempt.lockedUntil = now.plus(LOCK_DURATION);
            }
            return attempt;
        });
    }

    public void registrarSucesso(String email) {
        attempts.remove(email);
    }

    private static final class Attempt {
        int failures;
        Instant lockedUntil;
    }
}
