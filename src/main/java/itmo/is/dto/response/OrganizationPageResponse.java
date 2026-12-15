package itmo.is.dto.response;

import java.util.List;

public record OrganizationPageResponse(
        List<OrganizationResponse> content,
        long totalElements,
        int totalPages,
        int number,
        int size) {}
