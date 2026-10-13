package itmo.is.dto.request;

import itmo.is.model.OrganizationType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record OrganizationFilter(
        String name,
        String fullName,
        OrganizationType type,
        String officialAddressStreet,
        String postalAddressStreet,
        @Min(0)
        @Max(10000000)
        Integer page,
        @Min(1)
        @Max(100)
        Integer size,
        String sort
) {
    public OrganizationFilter {
        if (page == null) page = 0;
        if (size == null) size = 10;
    }
}