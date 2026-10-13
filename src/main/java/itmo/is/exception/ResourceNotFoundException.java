package itmo.is.exception;

import lombok.Getter;

public class ResourceNotFoundException extends RuntimeException {
    @Getter
    private final String field;

    public ResourceNotFoundException(String resourceName, String field, long id) {
        super(String.format("Не найден объект «%s» с id = %d", resourceName, id));
        this.field = field;
    }
}
