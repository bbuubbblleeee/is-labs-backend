package itmo.is.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;

@Builder
public record AddressRequest(
        @Min(0)
        Long id,
        String street,

        @Nullable
        @Valid
        LocationRequest town) {

    @AssertTrue(message = "При заполнении адреса нужно выбрать либо существующий объект, либо ввести улицу/город")
    public boolean isAddressValid() {
        return id != null || street != null;
    }
}
