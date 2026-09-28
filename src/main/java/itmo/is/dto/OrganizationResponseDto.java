package itmo.is.dto;

import itmo.is.model.OrganizationType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter @Setter
public class OrganizationResponseDto {
    private long id;
    private String name;
    private CoordinatesDto coordinatesDto;
    private Date creationDate;
    private AddressDto officialAddressDto;
    private double annualTurnover;
    private long employeesCount;
    private Double rating;
    private String fullName;
    private OrganizationType type;
    private AddressDto postalAddressDto;
}
