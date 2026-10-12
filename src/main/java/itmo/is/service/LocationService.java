package itmo.is.service;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.AddressMapper;
import itmo.is.mapper.LocationMapper;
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
public class LocationService {
    private final LocationDao locationDao;
    private final LocationMapper locationMapper;


    public LocationResponse save(LocationRequest request) {
        // todo: сейчас если есть id, то возвращается существующий объект, а в идеале новый создавать

        Location location = resolve(request);
        locationDao.save(location);
        return locationMapper.toResponse(location);
    }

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
        Location location = findByIdOrThrow(id);
        locationDao.clearTownReferences(location);
        locationDao.remove(location);
    }

    public @Nullable Location resolve(@Nullable LocationRequest request) {
        if (request == null) {
            return null;
        }
        if (request.id() == null) {
            Location location = locationMapper.toEntity(request);
            locationDao.save(location);
            return location;
        }
        return findByIdOrThrow(request.id());
    }

    private Location findByIdOrThrow(Long id) {
        Location location = locationDao.findById(id);
        if (location == null) {
            throw new ResourceNotFoundException("location.id", id);
        }
        return location;
    }

}