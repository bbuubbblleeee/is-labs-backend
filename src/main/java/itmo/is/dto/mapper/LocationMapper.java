package itmo.is.dto.mapper;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequest;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationMapper implements Mapper<Location, LocationRequest> {
    private final LocationDao locationDao;

    @Override
    public Location mapToModel(LocationRequest locationDto) {
        if (locationDto.getId() == null) {
            return Location.builder()
                    .x(locationDto.getX())
                    .y(locationDto.getY())
                    .z(locationDto.getZ())
                    .build();
        }
        return locationDao.findById(locationDto.getId());
    }
}
