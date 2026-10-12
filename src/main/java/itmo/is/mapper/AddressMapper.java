package itmo.is.mapper;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.model.Address;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressMapper {
    private final ModelMapper modelMapper;

    public @Nullable Address toEntity(@Nullable AddressRequest addressRequest, Location town) {
        if (addressRequest == null) {
            return null;
        }
        return Address.builder()
                .street(addressRequest.street())
                .town(town)
                .build();
    }

    public AddressResponse toResponse(Address address) {
        return modelMapper.map(address, AddressResponse.class);
    }
}
