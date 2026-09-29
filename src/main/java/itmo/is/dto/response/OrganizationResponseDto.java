package itmo.is.dto.response;

import itmo.is.dto.request.AddressRequestDto;
import itmo.is.dto.request.CoordinatesRequestDto;
import itmo.is.model.OrganizationType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter @Setter
public class OrganizationResponseDto {
    private long id;
    private String name;
    private CoordinatesResponseDto coordinates;
    private Date creationDate;
    private AddressResponseDto officialAddress;
    private double annualTurnover;
    private long employeesCount;
    private Double rating;
    private String fullName;
    private OrganizationType type;
    private AddressResponseDto postalAddress;
}
