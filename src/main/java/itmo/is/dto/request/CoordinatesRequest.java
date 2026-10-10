package itmo.is.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CoordinatesRequest(
        @Min(0)
        Long id,

        @Min(-558)
        Long x,

        @NotNull
        @DecimalMin(value = "-999", inclusive = false)
        Double y
) {

    @AssertTrue(message = "При заполнении координат нужно выбрать либо существующий объект, либо ввести x и y")
    public boolean getIfCoordinatesValid() {
        return id != null || (x != null && y != null);
    }
}
