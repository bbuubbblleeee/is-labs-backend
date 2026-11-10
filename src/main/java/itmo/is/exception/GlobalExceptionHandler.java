package itmo.is.exception;

import itmo.is.dto.response.ErrorResponse;
import itmo.is.util.Messages;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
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

import java.sql.SQLException;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private static final Log log = LogFactory.getLog(GlobalExceptionHandler.class);
    private final Messages messages;

    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(ResourceNotFoundException exception) {
        String message = messages.getMessage(exception.getMessage(),
                new Object[]{exception.getResourceName(), exception.getId()});
        ErrorResponse errorResponse = new ErrorResponse(message,
                Map.of(exception.getField(), message));
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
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

        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_query"), errors);
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = {IllegalReplacementIdException.class, BadRequestException.class})
    public ResponseEntity<ErrorResponse> handleBadRequestFieldAwareException(Exception exception) {
        FieldAware fieldAware = (FieldAware) exception;
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(),
                Map.of(fieldAware.getField(), exception.getMessage()));
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(value = ImportFileException.class)
    public ResponseEntity<ErrorResponse> handleException(ImportFileException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), exception.getErrors());
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Запрос на импорт пришёл не как multipart/form-data или файл слишком большой
    @ExceptionHandler(value = MultipartException.class)
    public ResponseEntity<ErrorResponse> handleException(MultipartException exception) {
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_query"),
                Map.of("file", messages.getMessage("error.invalid_value")));
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleException(HttpMessageNotReadableException exception) {
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_query_body"), Map.of());
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentTypeMismatchException exception) {
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_query"),
                Map.of(exception.getName(), messages.getMessage("error.invalid_value")));
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleException(MissingServletRequestParameterException exception) {
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_query"),
                Map.of(exception.getParameterName(), messages.getMessage("error.required_value")));
        log.error(errorResponse);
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
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.invalid_data"), errors);
        log.error(errorResponse);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = {UsernameNotFoundException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(AuthenticationException exception) {
        String message = messages.getMessage("error.bad_credentials");
        log.error(message);
        return new ResponseEntity<>(new ErrorResponse(message, Map.of()), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = TransactionSystemException.class)
    public ResponseEntity<ErrorResponse> handleException(TransactionSystemException exception) {
        log.error(exception);
        if (exception.getRootCause() instanceof ConstraintViolationException violation) {
            return handleException(violation);
        }
        return handleException((Exception) exception);
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        log.error(exception);
        if (exception instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            return new ResponseEntity<>(new ErrorResponse(messages.getMessage("error.query_error",
                    new Object[]{status.value()}), Map.of()), status);
        }
        // SERIALIZABLE-транзакция не смогла выполниться из-за параллельной транзакции
        if (hasSqlState(exception, "40001")) {
            ErrorResponse errorResponse = new ErrorResponse(
                    messages.getMessage("error.serialization_failure"),
                    Map.of());
            return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
        // Нарушение ограничения БД
        if (hasSqlState(exception, "23")) {
            ErrorResponse errorResponse = new ErrorResponse(
                    messages.getMessage("error.integrity_violation"),
                    Map.of());
            return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
        log.error("Необработанная ошибка", exception);
        ErrorResponse errorResponse = new ErrorResponse(messages.getMessage("error.server_error"), Map.of());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private boolean hasSqlState(Throwable exception, String sqlStatePrefix) {
        log.error(exception);
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getSQLState() != null
                    && sqlException.getSQLState().startsWith(sqlStatePrefix)) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }

}
