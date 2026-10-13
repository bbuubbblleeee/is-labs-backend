package itmo.is.service;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.LocationMapper;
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
public class LocationService {
    private final LocationDao locationDao;
    private final LocationMapper locationMapper;
    private final ApplicationEventPublisher eventPublisher;


    public LocationResponse save(LocationRequest request) {
        if (request.id() != null) {
            throw new BadRequestException("При создании локации нельзя передавать id", "id");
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


    public void removeById(Long id) {
        Location location = findByIdOrThrow(id, "id");
        locationDao.clearTownReferences(location);
        locationDao.remove(location);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.LOCATIONS, action, id));
    }

    public @Nullable Location resolve(@Nullable LocationRequest request, String path) {
        if (request == null) {
            return null;
        }
        if (request.id() == null) {
            Location location = locationMapper.toEntity(request);
            locationDao.save(location);
            return location;
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private Location findByIdOrThrow(Long id, String field) {
        Location location = locationDao.findById(id);
        if (location == null) {
            throw new ResourceNotFoundException("локация", field, id);
        }
        return location;
    }

}