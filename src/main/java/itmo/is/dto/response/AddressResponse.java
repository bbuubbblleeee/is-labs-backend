package itmo.is.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AddressResponse {
    private Long id;
    private String street;
    private LocationResponse town;
}
