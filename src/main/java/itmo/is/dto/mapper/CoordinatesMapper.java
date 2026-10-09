package itmo.is.dto.mapper;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordinatesMapper implements Mapper<Coordinates, CoordinatesRequest> {
    private final CoordinatesDao coordinatesDao;

    @Override
    public Coordinates mapToModel(CoordinatesRequest coordinatesDto) {
        if (coordinatesDto.getId() == null) {
            return Coordinates.builder()
                    .x(coordinatesDto.getX())
                    .y(coordinatesDto.getY())
                    .build();
        }
        return coordinatesDao.findById(coordinatesDto.getId());
    }
}
