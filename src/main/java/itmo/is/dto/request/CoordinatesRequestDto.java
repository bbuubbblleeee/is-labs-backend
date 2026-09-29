package itmo.is.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CoordinatesRequestDto {
    @Min(0)
    private Long id;

    @Min(-558)
    private Long x;

    @DecimalMin(value = "-999", inclusive = false)
    private Double y;


    @AssertTrue(message = "При заполнении координат нужно выбрать либо существующий объект, либо ввести x и y")
    public boolean isValid() {
        return id != null || (x != null && y != null);
    }





}
