package itmo.is.websocket;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

public enum EntityType {
    ORGANIZATION("organization"),
    COORDINATES("coordinates"),
    ADDRESSES("addresses"),
    LOCATIONS("locations");

    @JsonValue
    @Getter
    private final String value;

    EntityType(String value) {
        this.value = value;
    }
}
