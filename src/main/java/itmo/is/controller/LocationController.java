package itmo.is.controller;

import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.dto.response.LocationResponse;
import itmo.is.dto.response.LocationWithUsageResponse;
import itmo.is.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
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
        locationService.removeById(id);
    }
}