package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.IllegalReplacementIdException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Coordinates;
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
public class CoordinatesService {
    private final CoordinatesDao coordinatesDao;
    private final CoordinatesMapper coordinatesMapper;
    private final ApplicationEventPublisher eventPublisher;

    public CoordinatesResponse save(CoordinatesRequest request) {
        if (request.id() != null) {
            throw new BadRequestException("При создании координат нельзя передавать id", "id");
        }
        Coordinates coordinates = resolve(request, "");
        coordinatesDao.save(coordinates);
        publish(ActionType.CREATE, coordinates.getId());
        return coordinatesMapper.toResponse(coordinates);
    }

    @Transactional(readOnly = true)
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
        Coordinates coordinates = findByIdOrThrow(id, "id");
        long usageCount = coordinatesDao.countUsage(id);
        if (usageCount == 0){
            coordinatesDao.remove(coordinates);
            publish(ActionType.DELETE, id);
            return;
        }
        if (replacementId == null) {
            throw new IllegalReplacementIdException("Координаты используются, выберите замену", "replacementId");
        }
        if (replacementId.equals(id)) {
            throw new IllegalReplacementIdException("Удаляемые и замещающие координаты не могут быть одним объектом", "replacementId");
        }
        Coordinates newCoordinates = findByIdOrThrow(replacementId, "replacementId");
        coordinatesDao.rebind(coordinates, newCoordinates);
        coordinatesDao.remove(coordinates);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.COORDINATES, action, id));
    }

    public Coordinates resolve(CoordinatesRequest request, String path) {
        if (request.id() == null) {
            Coordinates coordinates = coordinatesMapper.toEntity(request);
            coordinatesDao.save(coordinates);
            return coordinates;
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private Coordinates findByIdOrThrow(Long id, String field) {
        Coordinates coordinates = coordinatesDao.findById(id);
        if (coordinates == null) {
            throw new ResourceNotFoundException("координаты", field, id);
        }
        return coordinates;
    }

}
