package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

public class CoordinatesWithUsageResponse extends CoordinatesResponse {
    @Setter
    @Getter
    private long usageCount;
}
