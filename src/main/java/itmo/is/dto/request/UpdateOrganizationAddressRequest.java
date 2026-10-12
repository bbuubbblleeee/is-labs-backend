package itmo.is.dto.request;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UpdateOrganizationAddressRequest {
    @NotNull
    private AddressType target;
    @NotNull
    @Valid
    private AddressRequest address;

    public enum AddressType {
        POSTAL,
        OFFICIAL
    }
}
