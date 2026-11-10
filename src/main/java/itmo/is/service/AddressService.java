package itmo.is.service;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.IllegalReplacementIdException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.AddressMapper;
import itmo.is.model.Address;
import itmo.is.model.Location;
import itmo.is.repository.AddressRepository;
import itmo.is.repository.projection.UsageCount;
import itmo.is.util.FieldPath;
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final LocationService locationService;
    private final ApplicationEventPublisher eventPublisher;
    private final Messages messages;

    public @NonNull AddressResponse save(@NonNull AddressRequest request) {
        if (request.id() != null) {
            throw new BadRequestException(messages.getMessage("address.error.no_id_in_create_function"), "id");
        }
        Address address = resolve(request, "");
        publish(ActionType.CREATE, address.getId());
        return addressMapper.toResponse(address);
    }

    @Transactional(readOnly = true)
    public List<AddressWithUsageResponse> findAll() {
        List<Address> addresses = addressRepository.findAllByOrderByIdAsc();
        Map<Long, Long> usageCount = addressRepository.countUsages().stream()
                .collect(Collectors.toMap(UsageCount::id, UsageCount::count));
        List<AddressWithUsageResponse> response = new ArrayList<>();
        for (Address address : addresses) {
            response.add(addressMapper
                    .toResponseWithUsage(address,
                            usageCount.getOrDefault(address.getId(), 0L)));
        }
        return response;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void removeById(@NonNull Long id, @Nullable Long replacementId) {
        Address address = findByIdOrThrow(id, "id");
        long usageCount = addressRepository.countUsagesById(id);
        if (usageCount == 0){
            addressRepository.delete(address);
            publish(ActionType.DELETE, id);
            return;
        }
        if (replacementId == null) {
            throw new IllegalReplacementIdException(messages.getMessage("address.error.replace_required"),
                    "replacementId");
        }
        if (replacementId.equals(id)) {
            throw new IllegalReplacementIdException(messages
                    .getMessage("address.error.replacement_and_delete_equals"), "replacementId");
        }
        Address newAddress = findByIdOrThrow(replacementId, "replacementId");
        addressRepository.rebind(address, newAddress);
        addressRepository.delete(address);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.ADDRESSES, action, id));
    }

    public @NonNull Address resolve(@NonNull AddressRequest request, String path) {
        if (request.id() == null) {
            Location location = request.town() == null ? null :
                    locationService.resolve(request.town(), FieldPath.join(path, "town"));
            return addressRepository.save(addressMapper.toEntity(request, location));
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private @NonNull Address findByIdOrThrow(@NonNull Long id, String field) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("адрес", field, id));
    }

}
