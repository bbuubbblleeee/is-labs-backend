package itmo.is.service;

import itmo.is.dao.OrganizationDao;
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
import itmo.is.util.Messages;
import itmo.is.websocket.ActionType;
import itmo.is.websocket.EntityChangedEvent;
import itmo.is.websocket.EntityType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationDao organizationDao;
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

    public @NonNull OrganizationResponse save(@NonNull OrganizationRequest request) {
        Organization organization = resolve(request);
        organizationDao.save(organization);
        publish(ActionType.CREATE, organization.getId());
        return organizationMapper.toResponse(organization);
    }

    public @NonNull OrganizationResponse update(@NonNull Long id, @NonNull OrganizationRequest request) {
        Organization oldOrganization = getById(id);
        Organization newOrganization = resolve(request);
        updateOrganization(oldOrganization, newOrganization);
        publish(ActionType.UPDATE, id);
        return organizationMapper.toResponse(oldOrganization);
    }

    public void removeById(@NonNull Long id) {
        Organization organization = getById(id);
        organizationDao.remove(organization);
        publish(ActionType.DELETE, id);
    }

    private void publish(ActionType action, long id) {
        eventPublisher.publishEvent(new EntityChangedEvent(EntityType.ORGANIZATION, action, id));
    }

    private @NonNull Organization getById(@NonNull Long id) {
        Organization organization = organizationDao.findById(id);
        if (organization == null) {
            throw new ResourceNotFoundException("организация", "id", id);
        }
        return organization;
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
    public @NonNull OrganizationPageResponse findAll(@NonNull OrganizationFilter filter) {
        List<Organization> organizations = organizationDao.findAll(filter);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        Long totalElements = organizationDao.count(filter);
        int totalPages = totalElements == 0 ? 0 : Math.toIntExact((totalElements + filter.size() - 1) / filter.size());
        return organizationMapper.toPageResponse(response, totalElements, totalPages, filter.page(), filter.size());
    }

    @Transactional(readOnly = true)
    public List<RatingGroupResponse> findRatingGroups() {
        return organizationDao.findRatingGroups();
    }

    @Transactional(readOnly = true)
    public long findRatingLess(double rating) {
        return organizationDao.findRatingLess(rating);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findTypeGreater(@NonNull OrganizationType type) {
        List<OrganizationType> greaterTypes = Arrays.stream(OrganizationType.values())
                .filter(t -> t.compareTo(type) > 0)
                .toList();
        if (greaterTypes.isEmpty()) {
            return List.of();
        }
        List<Organization> organizations = organizationDao.findByTypes(greaterTypes);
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
        List<Organization> organizations = organizationDao.findWithTopTurnover(limit);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

    public List<OrganizationResponse> changeAddressOfTwoLargest(@NonNull UpdateOrganizationAddressRequest request) {
        Address address = addressService.resolve(request.getAddress(), "address");
        List<Organization> organizations = organizationDao.findWithTopTurnover(2);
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

}
