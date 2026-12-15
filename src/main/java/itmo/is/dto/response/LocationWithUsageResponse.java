package itmo.is.dto.response;

public record LocationWithUsageResponse(Long id, Integer x, float y, long z, long usageCount) {}
