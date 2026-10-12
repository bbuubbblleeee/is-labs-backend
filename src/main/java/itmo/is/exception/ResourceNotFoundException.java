package itmo.is.exception;

import lombok.Getter;

public class ResourceNotFoundException extends RuntimeException {
    @Getter
    private final String field;

    public ResourceNotFoundException(String field, long id) {
        super(String.format("Ресурс %s с id = %d не найден(а)", field, id));
        this.field = field;
    }
}
