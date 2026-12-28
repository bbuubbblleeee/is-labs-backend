package itmo.is.exception;

import itmo.is.dto.response.ErrorResponse;
import itmo.is.util.Messages;
import itmo.is.util.SqlStates;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.server.ResponseStatusException;

import itmo.is.storage.ImportFileStorage.StorageUnavailableException;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());
    private final Messages messages;

    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(ResourceNotFoundException exception) {
        String message = messages.getMessage(exception.getMessage(),
                new Object[]{exception.getResourceName(), exception.getId()});
        return error(HttpStatus.NOT_FOUND, message, Map.of(exception.getField(), message));
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentNotValidException exception) {
        BindingResult result = exception.getBindingResult();
        Map<String, String> errors = result.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.isBindingFailure() || error.getDefaultMessage() == null
                                ? messages.getMessage("error.invalid_value")
                                : error.getDefaultMessage(),
                        (existingValue, newValue) -> existingValue
                ));

        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_query"), errors);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleException(BadRequestException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(),
                Map.of(exception.getField(), exception.getMessage()));
    }

    @ExceptionHandler(value = ImportFileException.class)
    public ResponseEntity<ErrorResponse> handleException(ImportFileException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), exception.getErrors());
    }

    // Запрос на импорт пришёл не как multipart/form-data или файл слишком большой
    @ExceptionHandler(value = MultipartException.class)
    public ResponseEntity<ErrorResponse> handleException(MultipartException exception) {
        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_query"),
                Map.of("file", messages.getMessage("error.invalid_value")));
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleException(HttpMessageNotReadableException exception) {
        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_query_body"), Map.of());
    }

    @ExceptionHandler(value = MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentTypeMismatchException exception) {
        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_query"),
                Map.of(exception.getName(), messages.getMessage("error.invalid_value")));
    }

    @ExceptionHandler(value = MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleException(MissingServletRequestParameterException exception) {
        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_query"),
                Map.of(exception.getParameterName(), messages.getMessage("error.required_value")));
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleException(ConstraintViolationException exception) {
        Map<String, String> errors = exception.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (existingValue, newValue) -> existingValue
                ));
        return error(HttpStatus.BAD_REQUEST, messages.getMessage("error.invalid_data"), errors);
    }

    @ExceptionHandler(value = {UsernameNotFoundException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(AuthenticationException exception) {
        return error(HttpStatus.UNAUTHORIZED, messages.getMessage("error.bad_credentials"), Map.of());
    }

    @ExceptionHandler(value = TransactionSystemException.class)
    public ResponseEntity<ErrorResponse> handleException(TransactionSystemException exception) {
        if (exception.getRootCause() instanceof ConstraintViolationException violation) {
            return handleException(violation);
        }
        return handleException((Exception) exception);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(ResponseStatusException exception) {
        return error(exception.getStatusCode(), exception.getReason(), Map.of());
    }

    @ExceptionHandler(StorageUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleStorageUnavailable(StorageUnavailableException exception) {
        log.log(Level.WARNING, exception.getMessage(), exception);
        return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        if (exception instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            return error(status, messages.getMessage("error.query_error", new Object[]{status.value()}), Map.of());
        }
        if (SqlStates.contains(exception, SqlStates.SERIALIZATION_FAILURE)) {
            return error(HttpStatus.CONFLICT, messages.getMessage("error.serialization_failure"), Map.of());
        }
        if (SqlStates.contains(exception, "08") || SqlStates.contains(exception, "57P0")) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "База данных временно недоступна.", Map.of());
        }
        if (SqlStates.contains(exception, SqlStates.INTEGRITY_VIOLATION_CLASS)) {
            return error(HttpStatus.CONFLICT, messages.getMessage("error.integrity_violation"), Map.of());
        }
        log.log(Level.SEVERE, "Необработанная ошибка", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, messages.getMessage("error.server_error"), Map.of());
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatusCode status, String message,
                                                      Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, errors));
    }
}
