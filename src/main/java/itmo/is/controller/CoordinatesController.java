package itmo.is.controller;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.service.CoordinatesService;
import itmo.is.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coordinates")
@RequiredArgsConstructor
public class CoordinatesController {
    private final CoordinatesService coordinatesService;

    @PostMapping
    public CoordinatesResponse createCoordinates(@RequestBody @Valid CoordinatesRequest coordinatesRequest) {
        return coordinatesService.save(coordinatesRequest);
    }
//
//    @DeleteMapping
//    public CoordinatesResponse deleteCoordinates(@RequestBody @Valid CoordinatesRequest coordinatesRequest) {
//
//    }
}
