package com.dating.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

/** Глобальный обработчик исключений REST-контроллеров: преобразует ошибки в JSON-ответы с нужным HTTP-статусом. */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает прикладные ошибки: отвечает со статусом и сообщением исключения; ошибки 5xx дополнительно пишет в лог.
     *
     * @param ex прикладное исключение
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        if (ex.getStatus().is5xxServerError()) {
            log.error(ex.getMessage(), ex);
        }
        return error(ex.getStatus(), ex.getMessage());
    }

    /**
     * Обрабатывает неверный логин или пароль (HTTP 401).
     *
     * @param ex исключение аутентификации
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return error(HttpStatus.UNAUTHORIZED, "Неверное имя пользователя или пароль");
    }

    /**
     * Обрабатывает отказ в доступе (HTTP 403). Исключение выбрасывается проверкой @PreAuthorize;
     * без этого обработчика его перехватил бы запасной обработчик RuntimeException и вернул бы 400.
     *
     * @param ex исключение отказа в доступе
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return error(HttpStatus.FORBIDDEN, "Доступ запрещён");
    }

    /**
     * Обрабатывает нарушения уникальности и внешних ключей (HTTP 409).
     * Исходное SQL-сообщение пишется в лог и никогда не отправляется клиенту.
     *
     * @param ex исключение нарушения целостности данных
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return error(HttpStatus.CONFLICT, "Операция конфликтует с существующими данными");
    }

    /**
     * Обрабатывает ошибки проверки тела запроса (HTTP 400): собирает сообщения по именам полей.
     *
     * @param ex исключение проверки аргумента
     * @return ответ со списком ошибок по полям
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(ValidationErrorResponse.of(errors));
    }

    /**
     * Обрабатывает отсутствие обязательного параметра запроса или части multipart (файла) (HTTP 400).
     *
     * @param ex исключение об отсутствующем параметре или части запроса
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler({MissingServletRequestPartException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleMissingInput(Exception ex) {
        return error(HttpStatus.BAD_REQUEST, "Не передан обязательный параметр или файл");
    }

    /**
     * Обрабатывает превышение допустимого размера загружаемого файла (HTTP 413).
     *
     * @param ex исключение превышения размера
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleTooLarge(MaxUploadSizeExceededException ex) {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "Файл слишком большой (максимум 10 МБ на файл)");
    }

    /**
     * Обрабатывает обращение к несуществующему ресурсу (HTTP 404).
     *
     * @param ex исключение отсутствия ресурса
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "Не найдено");
    }

    /**
     * Обрабатывает запрос с неподдерживаемым HTTP-методом (HTTP 405).
     *
     * @param ex исключение неподдерживаемого метода
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "Метод не поддерживается");
    }

    /**
     * Обрабатывает прочие ошибки аутентификации (кроме неверного логина или пароля): HTTP 401 с общим сообщением.
     *
     * @param ex ошибка аутентификации
     * @return ответ с общим описанием ошибки
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        log.debug("Authentication failed: {}", ex.getMessage());
        return error(HttpStatus.UNAUTHORIZED, "Ошибка аутентификации");
    }

    /**
     * Обрабатывает тело запроса, которое не удалось прочитать (некорректный JSON, неверный тип поля): HTTP 400.
     *
     * @param ex ошибка разбора тела запроса
     * @return ответ с общим описанием ошибки
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, "Некорректное тело запроса");
    }

    /**
     * Обрабатывает значение параметра запроса или адреса неверного типа (например, нечисловой id): HTTP 400.
     *
     * @param ex ошибка преобразования типа
     * @return ответ с общим описанием ошибки
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "Некорректное значение параметра");
    }

    /**
     * Обрабатывает запрос, который не является корректной загрузкой файла (не multipart и т. п.): HTTP 400.
     *
     * @param ex ошибка разбора multipart-запроса
     * @return ответ с общим описанием ошибки
     */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipart(MultipartException ex) {
        return error(HttpStatus.BAD_REQUEST, "Некорректный запрос загрузки файла");
    }

    /**
     * Обрабатывает запрос с неподдерживаемым типом содержимого: HTTP 415.
     *
     * @param ex ошибка типа содержимого
     * @return ответ с общим описанием ошибки
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Неподдерживаемый тип содержимого");
    }

    /**
     * Запасной обработчик для остальных непроверяемых исключений: подробности пишутся только в лог,
     * клиенту отдаётся общее сообщение (внутренние тексты исключений — SQL, имена классов — наружу не попадают).
     *
     * @param ex непроверяемое исключение
     * @return ответ с общим описанием ошибки (HTTP 500)
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("Unexpected {}: {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }

    /**
     * Обрабатывает все остальные необработанные исключения (HTTP 500); подробности пишутся в лог, клиенту отдаётся общее сообщение.
     *
     * @param ex необработанное исключение
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unhandled exception", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }

    /**
     * Формирует ответ с заданным статусом и телом {@link ErrorResponse}.
     *
     * @param status HTTP-статус
     * @param message сообщение об ошибке
     * @return готовый HTTP-ответ
     */
    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message));
    }
}
