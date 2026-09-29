package itmo.is.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddressRequestDto {
    @Min(0)
    private Long id;
    private String street;

    @Valid
    private LocationRequestDto town;

    @AssertTrue(message = "При заполнении адреса нужно выбрать либо существующий объект, либо ввести улицу/город")
    public boolean isValid() {
        return id != null || street != null;
    }
}
