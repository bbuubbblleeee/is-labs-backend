package itmo.is.service;

import itmo.is.dao.AddressDao;
import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.exception.IllegalReplacementIdException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.AddressMapper;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {
    private final AddressDao addressDao;
    private final AddressMapper addressMapper;
    private final LocationService locationService;

    public AddressResponse save(AddressRequest request) {
        // todo: сейчас если есть id, то возвращается существующий объект, а в идеале новый создавать
        Address address = resolve(request);
        addressDao.save(address);
        return addressMapper.toResponse(address);
    }

    public List<AddressWithUsageResponse> findAll() {
        List<Address> addresses = addressDao.findAllWithTown();
        List<AddressWithUsageResponse> response = new ArrayList<>();
        Map<Long, Long> usageCount = addressDao.countUsages();
        for (Address address : addresses) {
            response.add(addressMapper
                    .toResponseWithUsage(address,
                            usageCount.getOrDefault(address.getId(), 0L)));
        }
        return response;
    }

    public void removeById(Long id, @Nullable Long replacementId) {
        Address address = findByIdOrThrow(id);
        long usageCount = addressDao.countUsage(id);
        if (usageCount == 0){
            addressDao.remove(address);
            return;
        }
        if (replacementId == null) {
            throw new IllegalReplacementIdException("Адрес используется, выберите замену", "address");
        }
        if (replacementId.equals(id)) {
            throw new IllegalReplacementIdException("Удаляемый и замещающий адреса не могут быть одним объектом", "address");
        }
        Address newAddress = findByIdOrThrow(replacementId);
        addressDao.rebind(address, newAddress);
        addressDao.remove(address);
    }

    public @Nullable Address resolve(@Nullable AddressRequest request) {
        if (request == null) {
            return null;
        }
        if (request.id() == null) {
            Location location = locationService.resolve(request.town());
            Address address = addressMapper.toEntity(request, location);
            addressDao.save(address);
            return address;
        }
        return findByIdOrThrow(request.id());
    }

    private Address findByIdOrThrow(Long id) {
        Address address = addressDao.findById(id);
        if (address == null) {
            throw new ResourceNotFoundException("address.id", id);
        }
        return address;
    }

}