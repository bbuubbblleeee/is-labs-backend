package itmo.is.mapper;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.model.Location;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
public class LocationMapper {
    public Location toEntity(LocationRequest request) {
        return Location.builder().x(request.x()).y(request.y()).z(request.z()).build();
    }

    public LocationWithUsageResponse toResponseWithUsage(Location entity, long usageCount) {
        return new LocationWithUsageResponse(entity.getId(), entity.getX(), entity.getY(), entity.getZ(), usageCount);
    }

    public @Nullable LocationResponse toResponse(@Nullable Location entity) {
        return entity == null ? null : new LocationResponse(entity.getId(), entity.getX(), entity.getY(), entity.getZ());
    }
}
