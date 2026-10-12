package itmo.is.controller;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.request.LocationRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.LocationResponse;
import itmo.is.service.CoordinatesService;
import itmo.is.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {
    private final LocationService locationService;

    @PostMapping
    public LocationResponse createLocation(@RequestBody @Valid LocationRequest locationRequest) {
        return locationService.save(locationRequest);
    }
}