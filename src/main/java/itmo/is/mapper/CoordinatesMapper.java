package itmo.is.mapper;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.model.Coordinates;
import org.springframework.stereotype.Component;

@Component
public class CoordinatesMapper {
    public Coordinates toEntity(CoordinatesRequest request) {
        return Coordinates.builder().x(request.x()).y(request.y()).build();
    }

    public CoordinatesWithUsageResponse toResponseWithUsage(Coordinates entity, long usageCount) {
        return new CoordinatesWithUsageResponse(entity.getId(), entity.getX(), entity.getY(), usageCount);
    }

    public CoordinatesResponse toResponse(Coordinates entity) {
        return new CoordinatesResponse(entity.getId(), entity.getX(), entity.getY());
    }
}
