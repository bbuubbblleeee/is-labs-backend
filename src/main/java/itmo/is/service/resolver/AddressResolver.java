package itmo.is.service.resolver;

import itmo.is.dao.AddressDao;
import itmo.is.dto.request.AddressRequestDto;
import itmo.is.dto.request.LocationRequestDto;
import itmo.is.model.Address;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressResolver implements Resolver<Address, AddressRequestDto> {
    private final AddressDao addressDao;
    private final LocationResolver locationResolver;

    @Override
    public Address resolve(AddressRequestDto addressDto) {
        if (addressDto.getId() == null) {
            LocationRequestDto locationRequestDto = addressDto.getTown();
            Location town = null;
            if (locationRequestDto != null) {
                town = locationResolver.resolve(addressDto.getTown());
            }

            return Address.builder()
                    .street(addressDto.getStreet())
                    .town(town)
                    .build();
        }
        return addressDao.findById(addressDto.getId());
    }
}
