package itmo.is.service;

import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Coordinates;
import itmo.is.repository.CoordinatesRepository;
import itmo.is.repository.OrganizationRepository;
import itmo.is.repository.projection.UsageCount;
import itmo.is.util.FieldPath;
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CoordinatesService {
    private final CoordinatesRepository coordinatesRepository;
    private final OrganizationRepository organizationRepository;
    private final CoordinatesMapper coordinatesMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Messages messages;

    public @NonNull CoordinatesResponse save(@NonNull CoordinatesRequest request) {
        if (request.id() != null) {
            throw new BadRequestException(messages.getMessage("coordinates.error.no_id_in_create_function"), "id");
        }
        Coordinates coordinates = resolve(request, "");
        publish(ActionType.CREATE, coordinates.getId());
        return coordinatesMapper.toResponse(coordinates);
    }

    @Transactional(readOnly = true)
    public List<CoordinatesWithUsageResponse> findAll() {
        List<Coordinates> coordinates = coordinatesRepository.findAll(Sort.by("id"));
        Map<Long, Long> usageCount = coordinatesRepository.countUsages().stream()
                .collect(Collectors.toMap(UsageCount::id, UsageCount::count));
        return coordinates.stream()
                .map(item -> coordinatesMapper.toResponseWithUsage(item, usageCount.getOrDefault(item.getId(), 0L)))
                .toList();
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void removeById(@NonNull Long id, @Nullable Long replacementId) {
        Coordinates coordinates = findByIdOrThrow(id, "id");
        if (organizationRepository.existsByCoordinatesId(id)) {
            if (replacementId == null) {
                throw new BadRequestException(messages.getMessage("coordinates.error.replace_required"),
                        "replacementId");
            }
            if (replacementId.equals(id)) {
                throw new BadRequestException(messages.getMessage("coordinates.error.replacement_and_delete_equals"),
                        "replacementId");
            }
            Coordinates replacement = findByIdOrThrow(replacementId, "replacementId");
            coordinatesRepository.rebind(coordinates, replacement);
        }
        coordinatesRepository.delete(coordinates);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.COORDINATES, action, id));
    }

    public @NonNull Coordinates resolve(@NonNull CoordinatesRequest request, String path) {
        if (request.id() == null) {
            return coordinatesRepository.save(coordinatesMapper.toEntity(request));
        }
        return findByIdOrThrow(request.id(), FieldPath.join(path, "id"));
    }

    private @NonNull Coordinates findByIdOrThrow(@NonNull Long id, String field) {
        return coordinatesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("координаты", field, id));
    }

}
