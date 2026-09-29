package itmo.is.service.resolver;

import itmo.is.dao.LocationDao;
import itmo.is.dto.request.LocationRequestDto;
import itmo.is.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationResolver implements Resolver<Location, LocationRequestDto> {
    private final LocationDao locationDao;

    @Override
    public Location resolve(LocationRequestDto locationDto) {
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
