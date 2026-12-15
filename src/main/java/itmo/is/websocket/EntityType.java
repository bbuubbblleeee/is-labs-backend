package itmo.is.websocket;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EntityType {
    ORGANIZATION("organization"),
    COORDINATES("coordinates"),
    ADDRESSES("addresses"),
    LOCATIONS("locations");

    @JsonValue
    private final String value;

    EntityType(String value) {
        this.value = value;
    }
}
