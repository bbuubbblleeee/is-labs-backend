package itmo.is.exception;

import itmo.is.dto.response.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Log log = LogFactory.getLog(GlobalExceptionHandler.class);

    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(ResourceNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(),
                Map.of(exception.getField(), exception.getMessage()));
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentNotValidException exception) {
        BindingResult result = exception.getBindingResult();
        Map<String, String> errors = result.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.isBindingFailure() || error.getDefaultMessage() == null
                                ? "Некорректное значение"
                                : error.getDefaultMessage(),
                        (existingValue, newValue) -> existingValue
                ));

        ErrorResponse errorResponse = new ErrorResponse("Некорректный запрос", errors);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = IllegalReplacementIdException.class)
    public ResponseEntity<ErrorResponse> handleException(IllegalReplacementIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(),
                Map.of(exception.getField(), exception.getMessage()));
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleException(BadRequestException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(),
                Map.of(exception.getField(), exception.getMessage()));
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleException(HttpMessageNotReadableException exception) {
        ErrorResponse errorResponse = new ErrorResponse("Некорректное тело запроса", Map.of());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentTypeMismatchException exception) {
        ErrorResponse errorResponse = new ErrorResponse("Некорректный запрос",
                Map.of(exception.getName(), "Некорректное значение"));
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleException(MissingServletRequestParameterException exception) {
        ErrorResponse errorResponse = new ErrorResponse("Некорректный запрос",
                Map.of(exception.getParameterName(), "Обязательный параметр"));
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleException(ConstraintViolationException exception) {
        Map<String, String> errors = exception.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (existingValue, newValue) -> existingValue
                ));
        ErrorResponse errorResponse = new ErrorResponse("Некорректные данные", errors);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = TransactionSystemException.class)
    public ResponseEntity<ErrorResponse> handleException(TransactionSystemException exception) {
        if (exception.getRootCause() instanceof ConstraintViolationException violation) {
            return handleException(violation);
        }
        return handleException((Exception) exception);
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        // Стандартные исключения Spring MVC (404 неизвестный путь, 405 неверный метод и т.п.) знают свой статус
        if (exception instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            return new ResponseEntity<>(new ErrorResponse("Ошибка запроса: " + status.value(), Map.of()), status);
        }
        // Нарушение ограничения БД (класс SQLSTATE 23): внешний ключ, уникальность, CHECK
        if (isIntegrityViolation(exception)) {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Операция нарушает целостность данных: объект мог быть изменён или использован другим пользователем",
                    Map.of());
            return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
        log.error("Необработанная ошибка", exception);
        ErrorResponse errorResponse = new ErrorResponse("Внутренняя ошибка сервера", Map.of());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private boolean isIntegrityViolation(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getSQLState() != null
                    && sqlException.getSQLState().startsWith("23")) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }
}
