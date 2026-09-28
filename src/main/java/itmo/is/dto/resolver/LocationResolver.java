package itmo.is.dto.resolver;

import itmo.is.dao.LocationDao;
import itmo.is.dto.LocationDto;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LocationResolver implements Resolver<Location, LocationDto> {
    private final LocationDao locationDao;

    @Override
    public Location resolve(LocationDto locationDto) {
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
