package itmo.is.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LocationResponseDto {
    private Long id;
    private Integer x;
    private Float y;
    private Long z;
}
