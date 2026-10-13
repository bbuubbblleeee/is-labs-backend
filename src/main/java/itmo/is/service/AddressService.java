package itmo.is.service;

import itmo.is.dao.AddressDao;
import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.IllegalReplacementIdException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.AddressMapper;
import itmo.is.model.Address;
import itmo.is.model.Location;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher eventPublisher;

    public AddressResponse save(AddressRequest request) {
        if (request.id() != null) {
            throw new BadRequestException("При создании адреса нельзя передавать id", "id");
        }
        Address address = resolve(request, "");
        addressDao.save(address);
        publish(ActionType.CREATE, address.getId());
        return addressMapper.toResponse(address);
    }

    @Transactional(readOnly = true)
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
        Address address = findByIdOrThrow(id, "id");
        long usageCount = addressDao.countUsage(id);
        if (usageCount == 0){
            addressDao.remove(address);
            publish(ActionType.DELETE, id);
            return;
        }
        if (replacementId == null) {
            throw new IllegalReplacementIdException("Адрес используется, выберите замену", "replacementId");
        }
        if (replacementId.equals(id)) {
            throw new IllegalReplacementIdException("Удаляемый и замещающий адреса не могут быть одним объектом", "replacementId");
        }
        Address newAddress = findByIdOrThrow(replacementId, "replacementId");
        addressDao.rebind(address, newAddress);
        addressDao.remove(address);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.ADDRESSES, action, id));
    }

    public @Nullable Address resolve(@Nullable AddressRequest request, String path) {
        if (request == null) {
            return null;
        }
        if (request.id() == null) {
            Location location = locationService.resolve(request.town(), FieldPath.join(path, "town"));
            Address address = addressMapper.toEntity(request, location);
            addressDao.save(address);
            return address;
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private Address findByIdOrThrow(Long id, String field) {
        Address address = addressDao.findById(id);
        if (address == null) {
            throw new ResourceNotFoundException("адрес", field, id);
        }
        return address;
    }

}