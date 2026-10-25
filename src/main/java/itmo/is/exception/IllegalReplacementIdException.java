package itmo.is.exception;

import lombok.Getter;

public class IllegalReplacementIdException extends RuntimeException implements FieldAware {
    @Getter
    private final String field;

    public IllegalReplacementIdException(String message, String field) {
        super(message);
        this.field = field;
    }
}
