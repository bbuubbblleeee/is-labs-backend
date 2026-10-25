package itmo.is.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder
public record AddressRequest(
        @Positive
        Long id,
        String street,

        @Nullable
        @Valid
        LocationRequest town) {

    @AssertTrue(message = "{validation.address.invalid}")
    public boolean isAddressValid() {
        return id != null || street != null;
    }
}
