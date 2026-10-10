package itmo.is.mapper;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationMapper implements Mapper<Location, LocationRequest, LocationResponse> {
    private final LocationDao locationDao;
    private final ModelMapper modelMapper;

    @Override
    public @Nullable Location toEntity(@Nullable LocationRequest locationRequest) {
        if (locationRequest == null) {
            return null;
        }
        if (locationRequest.id() == null) {
            return modelMapper.map(locationRequest, Location.class);
        }
        return locationDao.findById(locationRequest.id());
    }

    @Override
    public LocationResponse toResponse(Location location) {
        return modelMapper.map(location, LocationResponse.class);
    }
}
