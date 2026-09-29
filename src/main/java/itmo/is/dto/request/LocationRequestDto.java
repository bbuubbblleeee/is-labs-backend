package itmo.is.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LocationRequestDto {
    @Min(0)
    private Long id;

    private Integer x;

    private Float y;

    private Long z;

    @AssertTrue(message = "При заполнении локации нужно выбрать либо существующий объект, либо ввести x, y и z")
    public boolean isValid() {
        return id != null || (x != null && y != null && z != null);
    }
}
