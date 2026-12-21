package com.dating.exception;

import org.springframework.http.HttpStatus;

/**
 * Базовый класс для ошибок, которые напрямую соответствуют HTTP-статусу.
 * Сообщение возвращается клиенту API, поэтому оно должно быть понятным пользователю.
 */
public abstract class ApiException extends RuntimeException {

    /** HTTP-статус, с которым ошибка будет отправлена клиенту. */
    private final HttpStatus status;

    /**
     * Создаёт ошибку со статусом и сообщением.
     *
     * @param status HTTP-статус ответа
     * @param message сообщение для клиента
     */
    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /**
     * Создаёт ошибку со статусом, сообщением и первопричиной.
     *
     * @param status HTTP-статус ответа
     * @param message сообщение для клиента
     * @param cause исходное исключение, вызвавшее ошибку
     */
    protected ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    /**
     * Возвращает HTTP-статус ошибки.
     *
     * @return HTTP-статус для ответа клиенту
     */
    public HttpStatus getStatus() {
        return status;
    }
}
