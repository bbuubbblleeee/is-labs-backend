package itmo.is.dto.response;

import itmo.is.model.ImportStatus;

public record ImportOperationResponse(Long id, ImportStatus status, String username, Integer addedCount, String fileName) {}
