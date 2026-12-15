package itmo.is.mapper;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.model.Address;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressMapper {
    private final LocationMapper locationMapper;

    public Address toEntity(AddressRequest request, @Nullable Location town) {
        return Address.builder().street(request.street()).town(town).build();
    }

    public AddressWithUsageResponse toResponseWithUsage(Address address, long usageCount) {
        return new AddressWithUsageResponse(address.getId(), address.getStreet(),
                locationMapper.toResponse(address.getTown()), usageCount);
    }

    public @Nullable AddressResponse toResponse(@Nullable Address address) {
        return address == null ? null : new AddressResponse(address.getId(), address.getStreet(),
                locationMapper.toResponse(address.getTown()));
    }
}
