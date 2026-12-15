package itmo.is.dto.response;

import itmo.is.model.OrganizationType;

import java.util.Date;

public record OrganizationResponse(
        long id,
        String name,
        CoordinatesResponse coordinates,
        Date creationDate,
        AddressResponse officialAddress,
        double annualTurnover,
        long employeesCount,
        Double rating,
        String fullName,
        OrganizationType type,
        AddressResponse postalAddress) {}
