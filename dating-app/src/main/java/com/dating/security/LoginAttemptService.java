package com.dating.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Защита от перебора паролей на входе, хранящаяся в памяти.
 * После {@value #MAX_FAILURES} неудачных попыток с одним и тем же ключом в течение {@link #WINDOW}
 * последующие попытки отклоняются, пока окно не истечёт.
 * Состояние хранится отдельно в каждом экземпляре приложения и теряется при перезапуске.
 */
@Service
public class LoginAttemptService {

    /** Допустимое число неудачных попыток в течение окна. */
    private static final int MAX_FAILURES = 5;
    /** Длительность окна, считая от первой неудачной попытки. */
    private static final Duration WINDOW = Duration.ofMinutes(15);
    /** Размер таблицы попыток, после превышения которого устаревшие записи удаляются. */
    private static final int EVICTION_THRESHOLD = 10_000;

    /**
     * Состояние попыток для одного ключа.
     *
     * @param failures число неудачных попыток
     * @param firstFailure время первой неудачной попытки в текущем окне
     */
    private record Attempts(int failures, Instant firstFailure) {
        /**
         * Проверяет, истекло ли окно подсчёта попыток.
         *
         * @param now текущее время
         * @return {@code true}, если с первой неудачи прошло больше {@link #WINDOW}
         */
        boolean expired(Instant now) {
            return firstFailure.plus(WINDOW).isBefore(now);
        }
    }

    /** Попытки входа по ключам вида «ip|имя пользователя» (отдельный счётчик на каждую пару). */
    private final ConcurrentMap<String, Attempts> attempts = new ConcurrentHashMap<>();

    /**
     * Проверяет, заблокирован ли вход для ключа из-за превышения числа неудачных попыток.
     * Запись с истёкшим окном удаляется, и ключ считается разблокированным.
     *
     * @param key ключ, по которому ведётся подсчёт попыток
     * @return {@code true}, если вход нужно отклонить
     */
    public boolean isBlocked(String key) {
        Attempts current = attempts.get(key);
        if (current == null) {
            return false;
        }
        if (current.expired(Instant.now())) {
            attempts.remove(key, current);
            return false;
        }
        return current.failures() >= MAX_FAILURES;
    }

    /**
     * Регистрирует неудачную попытку входа. Если окно предыдущих попыток истекло, счёт начинается заново.
     * При слишком большом размере таблицы попутно удаляются устаревшие записи.
     *
     * @param key ключ, по которому ведётся подсчёт попыток
     */
    public void recordFailure(String key) {
        Instant now = Instant.now();
        if (attempts.size() > EVICTION_THRESHOLD) {
            attempts.values().removeIf(a -> a.expired(now));
        }
        attempts.merge(key, new Attempts(1, now), (old, fresh) ->
                old.expired(now) ? fresh : new Attempts(old.failures() + 1, old.firstFailure()));
    }

    /**
     * Сбрасывает счётчик неудачных попыток после успешного входа.
     *
     * @param key ключ, по которому ведётся подсчёт попыток
     */
    public void recordSuccess(String key) {
        attempts.remove(key);
    }
}
