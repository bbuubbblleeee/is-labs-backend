package itmo.is.dto;

import itmo.is.model.Location;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddressDto {
    @Min(0)
    private Long id;
    private String street;
    private Location town;

    @AssertTrue(message = "При заполнении адреса нужно выбрать либо существующий объект, либо ввести улицу/город")
    public boolean isValid() {
        return id != null || street != null;
    }
}
