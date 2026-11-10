package itmo.is.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class ImportFileException extends RuntimeException {
    private final Map<String, String> errors;

    public ImportFileException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }
}
