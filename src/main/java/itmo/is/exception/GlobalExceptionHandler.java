package itmo.is.exception;

import itmo.is.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
        // BindException
    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(ResourceNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse("Ресурс не найден",
                Map.of(exception.getField(), exception.getMessage()));
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentNotValidException exception) {
        BindingResult result = exception.getBindingResult();
        Map<String, String> errors = result.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Некорректное значение",
                        (existingValue, newValue) -> existingValue
                ));

        ErrorResponse errorResponse = new ErrorResponse("Некорректный запрос", errors);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = IllegalReplacementIdException.class)
    public ResponseEntity<ErrorResponse> handleException(IllegalReplacementIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse("Некорректное значение",
                Map.of(exception.getField(), exception.getMessage()));
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

//    @ExceptionHandler(value = Exception.class)
//    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
//        ErrorResponse errorResponse = new ErrorResponse("Внутренняя ошибка сервера",
//                Map.of("ошибка", exception.getMessage()));
//        return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
//    }
}
