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
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
        Organization organization = getById(id);
        return organizationMapper.toResponse(organization);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public @NonNull OrganizationResponse save(@NonNull OrganizationRequest request) {
        assertFullNameUnique(request.fullName(), null);
        Organization organization = organizationRepository.save(resolve(request));
        publish(ActionType.CREATE, organization.getId());
        return organizationMapper.toResponse(organization);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public @NonNull OrganizationResponse update(@NonNull Long id, @NonNull OrganizationRequest request) {
        assertFullNameUnique(request.fullName(), id);
        Organization oldOrganization = getById(id);
        Organization newOrganization = resolve(request);
        updateOrganization(oldOrganization, newOrganization);
        publish(ActionType.UPDATE, id);
        return organizationMapper.toResponse(oldOrganization);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void removeById(@NonNull Long id) {
        Organization organization = getById(id);
        organizationRepository.delete(organization);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.ORGANIZATION, action, id));
    }

    private @NonNull Organization getById(@NonNull Long id) {
        return organizationRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("организация", "id", id));
    }

    private void updateOrganization(@NonNull Organization oldOrganization, @NonNull Organization newOrganization) {
        oldOrganization.setName(newOrganization.getName());
        oldOrganization.setCoordinates(newOrganization.getCoordinates());
        oldOrganization.setAnnualTurnover(newOrganization.getAnnualTurnover());
        oldOrganization.setType(newOrganization.getType());
        oldOrganization.setFullName(newOrganization.getFullName());
        oldOrganization.setRating(newOrganization.getRating());
        oldOrganization.setEmployeesCount(newOrganization.getEmployeesCount());
        oldOrganization.setOfficialAddress(newOrganization.getOfficialAddress());
        oldOrganization.setPostalAddress(newOrganization.getPostalAddress());
    }

    private @NonNull Organization resolve(@NonNull OrganizationRequest request) {
        Coordinates coordinates = coordinatesService.resolve(request.coordinates(), "coordinates");
        Address officialAddress = request.officialAddress() == null ? null :
                addressService.resolve(request.officialAddress(), "officialAddress");
        Address postalAddress = addressService.resolve(request.postalAddress(), "postalAddress");
        return organizationMapper.toEntity(request, coordinates, officialAddress, postalAddress);
    }

    @Transactional(readOnly = true)
    //TODO
    public @NonNull OrganizationPageResponse findAll(@NonNull OrganizationFilter filter) {
        PageRequest pageRequest = PageRequest.of(filter.page(), filter.size(), parseSort(filter.sort()));
        Page<Organization> page = organizationRepository.findAll(OrganizationSpecifications.byFilter(filter),
                pageRequest);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : page.getContent()) {
            response.add(organizationMapper.toResponse(organization));
        }
        return organizationMapper.toPageResponse(response, page.getTotalElements(), page.getTotalPages(),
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
        return organizationRepository.findRatingGroups().stream()
                .map(group -> new RatingGroupResponse(group.rating(), group.count()))
                .toList();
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
        List<Organization> organizations = organizationRepository.findByTypeIn(greaterTypes);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findWithTopTurnover(int limit) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException(messages.getMessage("limit.error.should_be_between"), "limit");
        }
        List<Organization> organizations = organizationRepository.findTopByAnnualTurnover(Limit.of(limit));
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

    public List<OrganizationResponse> changeAddressOfTwoLargest(@NonNull UpdateOrganizationAddressRequest request) {
        Address address = addressService.resolve(request.getAddress(), "address");
        List<Organization> organizations = organizationRepository.findTopByAnnualTurnover(Limit.of(2));
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            switch (request.getTarget()){
                case POSTAL -> organization.setPostalAddress(address);
                case OFFICIAL -> organization.setOfficialAddress(address);
            }
            publish(ActionType.UPDATE, organization.getId());
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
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
