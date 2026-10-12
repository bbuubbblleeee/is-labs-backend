package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dao.LocationDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.LocationResponse;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.mapper.LocationMapper;
import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class LocationService {
    private final LocationDao locationDao;
    private final LocationMapper locationMapper;

    public LocationResponse save(LocationRequest request) {
        Location location = locationMapper.toEntity(request);
        locationDao.save(location);
        return locationMapper.toResponse(location);
    }

}