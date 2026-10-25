package itmo.is.mapper;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordinatesMapper {
    private final ModelMapper modelMapper;

    public @NonNull Coordinates toEntity(@NonNull CoordinatesRequest coordinatesRequest) {
        return modelMapper.map(coordinatesRequest, Coordinates.class);
    }

    public @NonNull CoordinatesWithUsageResponse toResponseWithUsage(@NonNull Coordinates coordinates, long usageCount) {
        CoordinatesWithUsageResponse response = modelMapper.map(coordinates, CoordinatesWithUsageResponse.class);
        response.setUsageCount(usageCount);
        return response;
    }

    public @NonNull CoordinatesResponse toResponse(@NonNull Coordinates coordinates) {
        return modelMapper.map(coordinates, CoordinatesResponse.class);
    }
}
