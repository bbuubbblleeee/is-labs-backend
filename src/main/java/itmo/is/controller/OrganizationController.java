package itmo.is.controller;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.request.UpdateOrganizationAddressRequest;
import itmo.is.dto.response.OrganizationPageResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.dto.response.RatingGroupResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.model.OrganizationType;
import itmo.is.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/organizations")
public class OrganizationController {
    private final OrganizationService organizationService;

    @GetMapping
    public OrganizationPageResponse findAll(@Valid OrganizationFilter filter) {
        return organizationService.findAll(filter);
    }

    @GetMapping("/special/rating-groups")
    public List<RatingGroupResponse> findRatingGroups() {
        return organizationService.findRatingGroups();
    }

    @GetMapping("/special/rating-less")
    public Long findRatingLess(@RequestParam("value") double rating) {
        return organizationService.findRatingLess(rating);
    }

    @GetMapping("/special/type-greater")
    public List<OrganizationResponse> findWithGreaterType(@RequestParam("type")OrganizationType type) {
        return organizationService.findTypeGreater(type);
    }

    @GetMapping("/special/top-turnover")
    public List<OrganizationResponse> findWithTopTurnover(@RequestParam(value = "limit", defaultValue = "5") int limit) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit должен быть от 1 до 100", "limit");
        }
        return organizationService.findWithTopTurnover(limit);
    }

    @PostMapping("/special/change-address-of-largest")
    public List<OrganizationResponse> changeAddressOfTwoLargest(@RequestBody @Valid UpdateOrganizationAddressRequest request) {
        return organizationService.changeAddressOfTwoLargest(request);
    }

    @GetMapping("/{id}")
    public OrganizationResponse getOrganization(@PathVariable Long id) {
        return organizationService.findById(id);
    }

    @PostMapping
    public OrganizationResponse createOrganization(@RequestBody @Valid OrganizationRequest request) {
        return organizationService.save(request);
    }

    @PutMapping("/{id}")
    public OrganizationResponse updateOrganization(@PathVariable Long id,
                                                   @RequestBody @Valid OrganizationRequest request) {
        return organizationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteOrganization(@PathVariable Long id) {
        organizationService.removeById(id);
    }
}
