package itmo.is.controller;

import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController()
@RequiredArgsConstructor
@RequestMapping("/api/organizations")
public class OrganizationController {
    private final OrganizationService organizationService;

    @GetMapping("/{id}")
    public OrganizationResponse getOrganization(@PathVariable Long id) {
        return organizationService.getById(id);
    }

    @PostMapping
    public OrganizationResponse createOrganization(@RequestBody @Valid OrganizationRequest request,
                                                   BindingResult result) {
        checkIfBindingResultHasErrors(result);
        return organizationService.save(request);
    }

    @PutMapping("/{id}")
    public OrganizationResponse updateOrganization(@PathVariable Long id,
                                                   @RequestBody @Valid OrganizationRequest request,
                                                   BindingResult result) {
        checkIfBindingResultHasErrors(result);
        return organizationService.update(id, request);
    }

    public void deleteOrganization(@PathVariable Long id) {
        organizationService.removeById(id);
    }

    private void checkIfBindingResultHasErrors(BindingResult result) {
        if (result.hasErrors()) {
            String errorMessage = result.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
