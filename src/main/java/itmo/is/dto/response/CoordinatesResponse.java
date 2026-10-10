package itmo.is.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CoordinatesResponse {
    private Long id;
    private long x;
    private Double y;
}
