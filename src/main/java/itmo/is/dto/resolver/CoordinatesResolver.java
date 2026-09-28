package itmo.is.dto.resolver;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.CoordinatesDto;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CoordinatesResolver implements Resolver<Coordinates, CoordinatesDto> {
    private final CoordinatesDao coordinatesDao;

    @Override
    public Coordinates resolve(CoordinatesDto coordinatesDto) {
        if (coordinatesDto.getId() == null) {
            return Coordinates.builder()
                    .x(coordinatesDto.getX())
                    .y(coordinatesDto.getY())
                    .build();
        }
        return coordinatesDao.findById(coordinatesDto.getId());
    }
}
