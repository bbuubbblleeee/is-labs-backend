package itmo.is.dto.mapper;

import itmo.is.dao.AddressDao;
import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.request.LocationRequest;
import itmo.is.model.Address;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressMapper implements Mapper<Address, AddressRequest> {
    private final AddressDao addressDao;
    private final LocationMapper locationMapper;

    @Override
    public Address mapToModel(AddressRequest addressDto) {
        if (addressDto.getId() == null) {
            LocationRequest locationRequest = addressDto.getTown();
            Location town = null;
            if (locationRequest != null) {
                town = locationMapper.mapToModel(addressDto.getTown());
            }

            return Address.builder()
                    .street(addressDto.getStreet())
                    .town(town)
                    .build();
        }
        return addressDao.findById(addressDto.getId());
    }
}
