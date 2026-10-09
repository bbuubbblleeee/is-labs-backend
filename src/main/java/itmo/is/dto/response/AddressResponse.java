package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddressResponse {
    private Long id;
    private String street;
    private LocationResponse town;
}
