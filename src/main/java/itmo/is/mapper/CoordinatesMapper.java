package itmo.is.mapper;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordinatesMapper {
    private final ModelMapper modelMapper;

    public @Nullable Coordinates toEntity(@Nullable CoordinatesRequest coordinatesRequest) {
        if (coordinatesRequest == null) {
            return null;
        }
        return modelMapper.map(coordinatesRequest, Coordinates.class);
    }

    public CoordinatesResponse toResponse(Coordinates coordinates) {
        return modelMapper.map(coordinates, CoordinatesResponse.class);
    }
}
