package itmo.is.mapper;

import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.model.Organization;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationMapper implements Mapper<Organization, OrganizationRequest, OrganizationResponse> {
    private final CoordinatesMapper coordinatesMapper;
    private final AddressMapper addressMapper;
    private final ModelMapper modelMapper;

    @Override
    public Organization toEntity(OrganizationRequest request) {
        return Organization.builder()
                .name(request.name())
                .coordinates(coordinatesMapper.toEntity(request.coordinates()))
                .officialAddress(addressMapper.toEntity(request.officialAddress()))
                .annualTurnover(request.annualTurnover())
                .employeesCount(request.employeesCount())
                .rating(request.rating())
                .fullName(request.fullName())
                .type(request.type())
                .postalAddress(addressMapper.toEntity(request.postalAddress()))
                .build();
    }

    @Override
    public OrganizationResponse toResponse(Organization organization) {
        return modelMapper.map(organization, OrganizationResponse.class);
    }
}