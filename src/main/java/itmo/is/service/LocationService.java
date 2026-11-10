package itmo.is.service;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.LocationMapper;
import itmo.is.model.Location;
import itmo.is.repository.LocationRepository;
import itmo.is.repository.projection.UsageCount;
import itmo.is.util.FieldPath;
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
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
public class LocationService {
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Messages messages;


    public @NonNull LocationResponse save(@NonNull LocationRequest request) {
        if (request.id() != null) {
            throw new BadRequestException(messages.getMessage("location.error.no_id_in_create_function"), "id");
        }
        Location location = resolve(request, "");
        publish(ActionType.CREATE, location.getId());
        return locationMapper.toResponse(location);
    }

    @Transactional(readOnly = true)
    public List<LocationWithUsageResponse> findAll() {
        List<Location> locations = locationRepository.findAll(Sort.by("id"));
        Map<Long, Long> usageCount = locationRepository.countUsages().stream()
                .collect(Collectors.toMap(UsageCount::id, UsageCount::count));
        List<LocationWithUsageResponse> response = new ArrayList<>();
        for (Location location : locations) {
            response.add(locationMapper
                    .toResponseWithUsage(location,
                            usageCount.getOrDefault(location.getId(), 0L)));
        }
        return response;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void removeById(@NonNull Long id) {
        Location location = findByIdOrThrow(id, "id");
        locationRepository.clearTownReferences(location);
        locationRepository.delete(location);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.LOCATIONS, action, id));
    }

    public @NonNull Location resolve(@NonNull LocationRequest request, String path) {
        if (request.id() == null) {
            return locationRepository.save(locationMapper.toEntity(request));
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private @NonNull Location findByIdOrThrow(@NonNull Long id, String field) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("локация", field, id));
    }

}
