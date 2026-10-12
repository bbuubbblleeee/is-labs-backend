package itmo.is.mapper;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationMapper{
    private final ModelMapper modelMapper;

    public @Nullable Location toEntity(@Nullable LocationRequest locationRequest) {
        if (locationRequest == null) {
            return null;
        }
        return modelMapper.map(locationRequest, Location.class);
    }

    public LocationWithUsageResponse toResponseWithUsage(Location location, long usageCount) {
        LocationWithUsageResponse response = modelMapper.map(location, LocationWithUsageResponse.class);
        response.setUsageCount(usageCount);
        return response;
    }

    public LocationResponse toResponse(Location location) {
        return modelMapper.map(location, LocationResponse.class);
    }
}
