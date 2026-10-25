package itmo.is.mapper;

import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationPageResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrganizationMapper {
    private final ModelMapper modelMapper;

    public @NonNull Organization toEntity(@NonNull OrganizationRequest request,
                                          @NonNull Coordinates coordinates,
                                          @Nullable Address officialAddress,
                                          @NonNull Address postalAddress) {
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

    public @NonNull OrganizationResponse toResponse(@NonNull Organization organization) {
        return modelMapper.map(organization, OrganizationResponse.class);
    }

    public @NonNull OrganizationPageResponse toPageResponse(@Nullable List<OrganizationResponse> content,
                                                       long totalElements,
                                                       int totalPages,
                                                       int number,
                                                       int size) {
        return new OrganizationPageResponse(content, totalElements, totalPages, number, size);
    }
}