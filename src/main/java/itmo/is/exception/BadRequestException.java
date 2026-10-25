package itmo.is.exception;

import lombok.Getter;

public class BadRequestException extends RuntimeException implements FieldAware {
    @Getter
    private final String field;

    public BadRequestException(String message, String field) {
        super(message);
        this.field = field;
    }
}
