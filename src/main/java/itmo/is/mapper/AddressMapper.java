package itmo.is.mapper;

import itmo.is.dao.AddressDao;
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
public class AddressMapper implements Mapper<Address, AddressRequest, AddressResponse> {
    private final AddressDao addressDao;
    private final LocationMapper locationMapper;
    private final ModelMapper modelMapper;

    @Override
    public @Nullable Address toEntity(@Nullable AddressRequest addressRequest) {
        if (addressRequest == null) {
            return null;
        }
        if (addressRequest.id() == null) {
            Location town = locationMapper.toEntity(addressRequest.town());
            return Address.builder()
                    .street(addressRequest.street())
                    .town(town)
                    .build();
        }
        return addressDao.findById(addressRequest.id());
    }

    @Override
    public AddressResponse toResponse(Address address) {
        return modelMapper.map(address, AddressResponse.class);
    }
}
