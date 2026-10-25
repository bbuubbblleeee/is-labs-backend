package itmo.is.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException implements FieldAware {
    private final String field;
    private final String resourceName;
    private final long id;

    public ResourceNotFoundException(String resourceName, String field, long id) {
        super("resource.error.not_found");
        this.field = field;
        this.resourceName = resourceName;
        this.id = id;
    }
}
