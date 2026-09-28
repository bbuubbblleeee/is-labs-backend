package itmo.is.dto.resolver;

import itmo.is.dao.AddressDao;
import itmo.is.dto.AddressDto;
import itmo.is.model.Address;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AddressResolver implements Resolver<Address, AddressDto> {
    private final AddressDao addressDao;

    @Override
    public Address resolve(AddressDto addressDto) {
        if (addressDto.getId() == null) {
            return Address.builder()
                    .street(addressDto.getStreet())
                    .town(addressDto.getTown())
                    .build();
        }
        return addressDao.findById(addressDto.getId());
    }
}
