package itmo.is.dto.response;

import itmo.is.model.OrganizationType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter @Setter
public class OrganizationResponse {
    private long id;
    private String name;
    private CoordinatesResponse coordinates;
    private Date creationDate;
    private AddressResponse officialAddress;
    private double annualTurnover;
    private long employeesCount;
    private Double rating;
    private String fullName;
    private OrganizationType type;
    private AddressResponse postalAddress;
}
