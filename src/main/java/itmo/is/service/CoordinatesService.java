package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.exception.IllegalReplacementIdException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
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


    public void removeById(Long id, @Nullable Long replacementId) {
        Coordinates coordinates = findByIdOrThrow(id);
        long usageCount = coordinatesDao.countUsage(id);
        if (usageCount == 0){
            coordinatesDao.remove(coordinates);
            return;
        }
        if (replacementId == null) {
            throw new IllegalReplacementIdException("Координаты используются, выберите замену", "coordinates");
        }
        if (replacementId.equals(id)) {
            throw new IllegalReplacementIdException("Удаляемые и замещающие координаты не могут быть одним объектом", "coordinates");
        }
        Coordinates newCoordinates = findByIdOrThrow(replacementId);
        coordinatesDao.rebind(coordinates, newCoordinates);
        coordinatesDao.remove(coordinates);
    }

    public Coordinates resolve(CoordinatesRequest request) {
        if (request.id() == null) {
            Coordinates coordinates = coordinatesMapper.toEntity(request);
            coordinatesDao.save(coordinates);
            return coordinates;
        }
        return findByIdOrThrow(request.id());
    }

    private Coordinates findByIdOrThrow(Long id) {
        Coordinates coordinates = coordinatesDao.findById(id);
        if (coordinates == null) {
            throw new ResourceNotFoundException("coordinates.id", id);
        }
        return coordinates;
    }

}
