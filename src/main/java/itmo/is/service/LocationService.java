package itmo.is.service;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.LocationMapper;
import itmo.is.model.Location;
import itmo.is.util.FieldPath;
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Transactional
public class LocationService {
    private final LocationDao locationDao;
    private final LocationMapper locationMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Messages messages;


    public @NonNull LocationResponse save(@NonNull LocationRequest request) {
        if (request.id() != null) {
            throw new BadRequestException(messages.getMessage("location.error.no_id_in_create_function"), "id");
        }
        Location location = resolve(request, "");
        locationDao.save(location);
        publish(ActionType.CREATE, location.getId());
        return locationMapper.toResponse(location);
    }

    @Transactional(readOnly = true)
    public List<LocationWithUsageResponse> findAll() {
        List<Location> locations = locationDao.findAll();
        List<LocationWithUsageResponse> response = new ArrayList<>();
        Map<Long, Long> usageCount = locationDao.countUsages();
        for (Location location : locations) {
            response.add(locationMapper
                    .toResponseWithUsage(location,
                            usageCount.getOrDefault(location.getId(), 0L)));
        }
        return response;
    }


    public void removeById(@NonNull Long id) {
        Location location = findByIdOrThrow(id, "id");
        locationDao.clearTownReferences(location);
        locationDao.remove(location);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.LOCATIONS, action, id));
    }

    public @NonNull Location resolve(@NonNull LocationRequest request, String path) {
        if (request.id() == null) {
            Location location = locationMapper.toEntity(request);
            locationDao.save(location);
            return location;
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private Location findByIdOrThrow(@NonNull Long id, String field) {
        Location location = locationDao.findById(id);
        if (location == null) {
            throw new ResourceNotFoundException("локация", field, id);
        }
        return location;
    }

}