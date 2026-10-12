package itmo.is.mapper;

import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationFilterResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrganizationMapper {
    private final ModelMapper modelMapper;

    public Organization toEntity(OrganizationRequest request,
                                 Coordinates coordinates,
                                 Address officialAddress,
                                 Address postalAddress) {
        return Organization.builder()
                .name(request.name())
                .coordinates(coordinates)
                .officialAddress(officialAddress)
                .annualTurnover(request.annualTurnover())
                .employeesCount(request.employeesCount())
                .rating(request.rating())
                .fullName(request.fullName())
                .type(request.type())
                .postalAddress(postalAddress)
                .build();
    }

    public OrganizationResponse toResponse(Organization organization) {
        return modelMapper.map(organization, OrganizationResponse.class);
    }

    public OrganizationFilterResponse toFilterResponse(List<OrganizationResponse> content,
                                                       long totalElements,
                                                       int totalPages,
                                                       int number,
                                                       int size) {
        return new OrganizationFilterResponse(content, totalElements, totalPages, number, size);
    }
}