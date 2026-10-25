package itmo.is.mapper;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.model.Address;
import itmo.is.model.Location;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressMapper {
    private final ModelMapper modelMapper;

    public @NonNull Address toEntity(@NonNull AddressRequest addressRequest, @Nullable Location town) {
        return Address.builder()
                .street(addressRequest.street())
                .town(town)
                .build();
    }


    public @NonNull AddressWithUsageResponse toResponseWithUsage(@NonNull Address address, long usageCount) {
        AddressWithUsageResponse response = modelMapper.map(address, AddressWithUsageResponse.class);
        response.setUsageCount(usageCount);
        return response;
    }

    public @NonNull AddressResponse toResponse(@NonNull Address address) {
        return modelMapper.map(address, AddressResponse.class);
    }
}
