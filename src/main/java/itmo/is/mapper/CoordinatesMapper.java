package itmo.is.mapper;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordinatesMapper implements Mapper<Coordinates, CoordinatesRequest, CoordinatesResponse> {
    private final CoordinatesDao coordinatesDao;
    private final ModelMapper modelMapper;

    @Override
    public @Nullable Coordinates toEntity(@Nullable CoordinatesRequest coordinatesRequest) {
        if (coordinatesRequest == null) {
            return null;
        }
        if (coordinatesRequest.id() == null) {
            return modelMapper.map(coordinatesRequest, Coordinates.class);
        }
        return coordinatesDao.findById(coordinatesRequest.id());
    }

    @Override
    public CoordinatesResponse toResponse(Coordinates coordinates) {
        return modelMapper.map(coordinates, CoordinatesResponse.class);
    }
}
