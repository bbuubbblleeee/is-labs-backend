package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddressResponseDto {
    private Long id;
    private String street;
    private LocationResponseDto town;
}
