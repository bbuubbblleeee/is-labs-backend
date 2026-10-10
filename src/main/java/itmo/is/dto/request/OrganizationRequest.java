package itmo.is.dto.request;

import itmo.is.model.OrganizationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Builder
public record OrganizationRequest (
        @NotBlank
        String name,

        @NotNull
        @Valid
        CoordinatesRequest coordinates,

        @Nullable
        @Valid
        AddressRequest officialAddress,

        @Positive
        @NotNull
        Double annualTurnover,

        @Positive
        @NotNull
        Long employeesCount,

        @Nullable
        @Positive
        Double rating,

        @NotBlank
        @Size(max = 1118)
        String fullName,

        @Nullable
        OrganizationType type,

        @NotNull
        @Valid
        AddressRequest postalAddress
){}
