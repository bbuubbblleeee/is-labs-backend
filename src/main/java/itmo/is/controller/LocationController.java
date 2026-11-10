package itmo.is.controller;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.service.LocationService;
import itmo.is.util.SerializationRetry;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {
    private final LocationService locationService;

    @GetMapping
    public List<LocationWithUsageResponse> findAll(){
        return locationService.findAll();
    }

    @PostMapping
    public LocationResponse createLocation(@RequestBody @Valid LocationRequest locationRequest) {
        return locationService.save(locationRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteCoordinates(@PathVariable Long id) {
        SerializationRetry.run(() -> locationService.removeById(id));
    }
}