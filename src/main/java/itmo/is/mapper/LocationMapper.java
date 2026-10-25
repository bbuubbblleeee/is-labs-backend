package itmo.is.mapper;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.model.Location;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationMapper{
    private final ModelMapper modelMapper;

    public @NonNull Location toEntity(@NonNull LocationRequest locationRequest) {
        return modelMapper.map(locationRequest, Location.class);
    }

    public @NonNull LocationWithUsageResponse toResponseWithUsage(@NonNull Location location, long usageCount) {
        LocationWithUsageResponse response = modelMapper.map(location, LocationWithUsageResponse.class);
        response.setUsageCount(usageCount);
        return response;
    }

    public @NonNull LocationResponse toResponse(@NonNull Location location) {
        return modelMapper.map(location, LocationResponse.class);
    }
}
