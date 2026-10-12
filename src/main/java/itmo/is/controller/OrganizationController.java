package itmo.is.controller;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationFilterResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/organizations")
public class OrganizationController {
    private final OrganizationService organizationService;

    @GetMapping
    public OrganizationFilterResponse findAll(@Valid OrganizationFilter filter) {
        return organizationService.findAll(filter);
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
