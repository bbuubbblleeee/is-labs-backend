package itmo.is.dto.request;

import itmo.is.model.OrganizationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter @Setter
public class OrganizationRequestDto {
    @NotBlank
    private String name;

    @NotNull
    @Valid
    private CoordinatesRequestDto coordinates;

    @Nullable
    @Valid
    private AddressRequestDto officialAddress;

    @Positive
    private double annualTurnover;

    @Positive
    private long employeesCount;

    @Nullable
    @Positive
    private Double rating;

    @NotBlank
    @Size(max = 1118)
    private String fullName;

    @Nullable
    private OrganizationType type;

    @NotNull
    @Valid
    private AddressRequestDto postalAddress;
}
