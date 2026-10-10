package itmo.is.dto.response;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LocationResponse {
    private Long id;
    private Integer x;
    private float y;
    private long z;
}
