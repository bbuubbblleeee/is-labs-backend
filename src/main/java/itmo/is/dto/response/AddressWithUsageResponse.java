package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

public class AddressWithUsageResponse extends AddressResponse {
    @Setter
    @Getter
    private long usageCount;
}
