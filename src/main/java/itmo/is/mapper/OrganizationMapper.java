package itmo.is.mapper;

import itmo.is.dto.response.OrganizationResponse;
import itmo.is.model.Organization;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationMapper {
    private final CoordinatesMapper coordinatesMapper;
    private final AddressMapper addressMapper;

    public OrganizationResponse toResponse(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                coordinatesMapper.toResponse(organization.getCoordinates()),
                organization.getCreationDate(),
                addressMapper.toResponse(organization.getOfficialAddress()),
                organization.getAnnualTurnover(),
                organization.getEmployeesCount(),
                organization.getRating(),
                organization.getFullName(),
                organization.getType(),
                addressMapper.toResponse(organization.getPostalAddress()));
    }
}
