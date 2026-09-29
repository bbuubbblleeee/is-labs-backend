package itmo.is.service.resolver;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequestDto;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordinatesResolver implements Resolver<Coordinates, CoordinatesRequestDto> {
    private final CoordinatesDao coordinatesDao;

    @Override
    public Coordinates resolve(CoordinatesRequestDto coordinatesDto) {
        if (coordinatesDto.getId() == null) {
            return Coordinates.builder()
                    .x(coordinatesDto.getX())
                    .y(coordinatesDto.getY())
                    .build();
        }
        return coordinatesDao.findById(coordinatesDto.getId());
    }
}
