package itmo.is.dto.response;

public record AddressWithUsageResponse(Long id, String street, LocationResponse town, long usageCount) {}
