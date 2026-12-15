package itmo.is.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateOrganizationAddressRequest(
        @NotNull AddressType target,
        @NotNull @Valid AddressRequest address) {

    public enum AddressType {
        POSTAL,
        OFFICIAL
    }
}
