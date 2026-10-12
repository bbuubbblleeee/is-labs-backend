package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

public class LocationWithUsageResponse extends LocationResponse {
    @Setter
    @Getter
    private long usageCount;
}
