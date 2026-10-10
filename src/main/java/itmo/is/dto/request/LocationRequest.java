package itmo.is.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record LocationRequest(
        @Min(0)
        Long id,

        @NotNull
        Integer x,

        @NotNull
        Float y,

        @NotNull
        Long z
) {

    @AssertTrue(message = "При заполнении локации нужно выбрать либо существующий объект, либо ввести x, y и z")
    public boolean isLocationValid() {
        return id != null || (x != null && y != null && z != null);
    }
}
