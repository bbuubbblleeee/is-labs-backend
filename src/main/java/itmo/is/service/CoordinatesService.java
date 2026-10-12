package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
