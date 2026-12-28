package itmo.is.service;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.request.UpdateOrganizationAddressRequest;
import itmo.is.dto.response.OrganizationPageResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.dto.response.RatingGroupResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.OrganizationMapper;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import itmo.is.model.OrganizationType;
import itmo.is.repository.OrganizationRepository;
import itmo.is.repository.OrganizationSpecifications;
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class OrganizationService {
    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "name", "creationDate", "annualTurnover", "employeesCount", "rating", "fullName", "type",
            "officialAddress.street", "postalAddress.street");

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;
    private final CoordinatesService coordinatesService;
    private final AddressService addressService;
    private final ApplicationEventPublisher eventPublisher;
    private final Messages messages;

    @Transactional(readOnly = true)
    public @NonNull OrganizationResponse findById(@NonNull Long id) {
        return organizationMapper.toResponse(getById(id));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public @NonNull OrganizationResponse save(@NonNull OrganizationRequest request) {
        Organization saved = insert(request);
        publish(ActionType.CREATE, saved.getId());
        return organizationMapper.toResponse(saved);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void saveForImport(OrganizationRequest request) {
        insert(request);
    }

    private Organization insert(OrganizationRequest request) {
        assertFullNameUnique(request.fullName(), null);
        Organization organization = new Organization();
        update(organization, request);
        return organizationRepository.save(organization);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public @NonNull OrganizationResponse update(@NonNull Long id, @NonNull OrganizationRequest request) {
        Organization organization = getById(id);
        assertFullNameUnique(request.fullName(), id);
        update(organization, request);
        publish(ActionType.UPDATE, id);
        return organizationMapper.toResponse(organization);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void removeById(@NonNull Long id) {
        organizationRepository.delete(organizationRepository.findById(id).orElseThrow(() -> notFound(id)));
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.ORGANIZATION, action, id));
    }

    private @NonNull Organization getById(@NonNull Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> notFound(id));
    }

    private ResourceNotFoundException notFound(long id) {
        return new ResourceNotFoundException("организация", "id", id);
    }

    private void update(Organization organization, OrganizationRequest request) {
        Coordinates coordinates = coordinatesService.resolve(request.coordinates(), "coordinates");
        Address officialAddress = addressService.resolve(request.officialAddress(), "officialAddress");
        Address postalAddress = addressService.resolve(request.postalAddress(), "postalAddress");
        organization.setCoordinates(coordinates);
        organization.setOfficialAddress(officialAddress);
        organization.setPostalAddress(postalAddress);
        organization.setName(request.name());
        organization.setAnnualTurnover(request.annualTurnover());
        organization.setEmployeesCount(request.employeesCount());
        organization.setRating(request.rating());
        organization.setFullName(request.fullName());
        organization.setType(request.type());
    }

    @Transactional(readOnly = true)
    public @NonNull OrganizationPageResponse findAll(@NonNull OrganizationFilter filter) {
        PageRequest pageRequest = PageRequest.of(filter.page(), filter.size(), parseSort(filter.sort()));
        Page<OrganizationResponse> page = organizationRepository
                .findAll(OrganizationSpecifications.byFilter(filter), pageRequest)
                .map(organizationMapper::toResponse);
        return new OrganizationPageResponse(page.getContent(), page.getTotalElements(), page.getTotalPages(),
                page.getNumber(), page.getSize());
    }

    private @NonNull Sort parseSort(String sort) {
        Sort byId = Sort.by(Sort.Direction.ASC, "id");
        if (sort == null || sort.isBlank()) {
            return byId;
        }
        String[] param = sort.split(",");
        String field = param[0].trim();
        String direction = param.length > 1 ? param[1].trim().toLowerCase() : "asc";
        if (!SORTABLE_FIELDS.contains(field)) {
            throw new BadRequestException(messages.getMessage("organization.filter.error.unknown_field",
                    new Object[]{field}), "sort");
        }
        Sort.Direction sortDirection = switch (direction) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new BadRequestException(messages.getMessage(
                    "organization.filter.error.unknown_direction", new Object[]{direction}), "sort");
        };
        return field.equals("id") ? Sort.by(sortDirection, "id") : Sort.by(sortDirection, field).and(byId);
    }

    @Transactional(readOnly = true)
    public List<RatingGroupResponse> findRatingGroups() {
        return organizationRepository.findRatingGroups();
    }

    @Transactional(readOnly = true)
    public long findRatingLess(double rating) {
        return organizationRepository.countByRatingLessThan(rating);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findTypeGreater(@NonNull OrganizationType type) {
        List<OrganizationType> greaterTypes = Arrays.stream(OrganizationType.values())
                .filter(t -> t.compareTo(type) > 0)
                .toList();
        if (greaterTypes.isEmpty()) {
            return List.of();
        }
        return organizationRepository.findByTypeInOrderByIdAsc(greaterTypes).stream()
                .map(organizationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findWithTopTurnover(int limit) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException(messages.getMessage("limit.error.should_be_between"), "limit");
        }
        return organizationRepository.findByOrderByAnnualTurnoverDescIdAsc(Limit.of(limit)).stream()
                .map(organizationMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public List<OrganizationResponse> changeAddressOfTwoLargest(@NonNull UpdateOrganizationAddressRequest request) {
        Address address = addressService.resolve(request.address(), "address");
        List<Organization> organizations = organizationRepository.findByOrderByAnnualTurnoverDescIdAsc(Limit.of(2));
        for (Organization organization : organizations) {
            switch (request.target()) {
                case POSTAL -> organization.setPostalAddress(address);
                case OFFICIAL -> organization.setOfficialAddress(address);
            }
            publish(ActionType.UPDATE, organization.getId());
        }
        return organizations.stream().map(organizationMapper::toResponse).toList();
    }

    private void assertFullNameUnique(String fullName, Long id) {
        boolean taken = id == null
                ? organizationRepository.existsByFullName(fullName)
                : organizationRepository.existsByFullNameAndIdNot(fullName, id);
        if (taken) {
            throw new BadRequestException(
                    messages.getMessage("validation.organization.full_name_already_exists"), "fullName");
        }
    }

}
