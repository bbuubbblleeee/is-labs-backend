package itmo.is.controller;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.service.CoordinatesService;
import itmo.is.util.SerializationRetry;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinates")
@RequiredArgsConstructor
public class CoordinatesController {
    private final CoordinatesService coordinatesService;

    @GetMapping
    public List<CoordinatesWithUsageResponse> findAll(){
        return coordinatesService.findAll();
    }

    @PostMapping
    public CoordinatesResponse createCoordinates(@RequestBody @Valid CoordinatesRequest coordinatesRequest) {
        return coordinatesService.save(coordinatesRequest);
    }


    @DeleteMapping("/{id}")
    public void deleteCoordinates(@PathVariable Long id,
                              @RequestParam(value = "replacementId", required = false) @Nullable Long replacementId) {
        SerializationRetry.run(() -> coordinatesService.removeById(id, replacementId));
    }

}
