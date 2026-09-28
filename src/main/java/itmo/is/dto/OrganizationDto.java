package itmo.is.dto;

import itmo.is.model.OrganizationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;


public class OrganizationDto {
    @NotBlank
    private String name;

    @NotNull
    @Valid
    private CoordinatesDto coordinatesDto;

    @Nullable
    @Valid
    private AddressDto officialAddressDto;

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
    private AddressDto postalAddressDto;
}
