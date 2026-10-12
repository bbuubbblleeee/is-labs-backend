package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class CoordinatesService {
    private final CoordinatesDao coordinatesDao;
    private final CoordinatesMapper coordinatesMapper;

    public CoordinatesResponse save(CoordinatesRequest request) {
        // todo: сейчас если есть id, то возвращается существующий объект, а в идеале новый создавать

        Coordinates coordinates = resolve(request);
        coordinatesDao.save(coordinates);
        return coordinatesMapper.toResponse(coordinates);
    }

    public List<CoordinatesWithUsageResponse> findAll() {
        List<Coordinates> coordinates = coordinatesDao.findAll();
        List<CoordinatesWithUsageResponse> response = new ArrayList<>();
        Map<Long, Long> usageCount = coordinatesDao.countUsages();
        for (Coordinates coordinate : coordinates) {
            response.add(coordinatesMapper
                    .toResponseWithUsage(coordinate,
                            usageCount.getOrDefault(coordinate.getId(), 0L)));
        }
        return response;
    }


    public Coordinates resolve(CoordinatesRequest request) {
        if (request.id() == null) {
            Coordinates coordinates = coordinatesMapper.toEntity(request);
            coordinatesDao.save(coordinates);
            return coordinates;
        }
        Coordinates coordinates = coordinatesDao.findById(request.id());
        if (coordinates == null) {
            throw new ResourceNotFoundException("coordinates.id", request.id());
        }
        return coordinates;
    }

}
