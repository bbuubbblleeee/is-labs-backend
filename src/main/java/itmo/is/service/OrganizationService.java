package itmo.is.service;

import itmo.is.dao.OrganizationDao;
import itmo.is.dto.request.OrganizationFilter;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.request.UpdateOrganizationAddressRequest;
import itmo.is.dto.response.OrganizationFilterResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.dto.response.RatingGroupResponse;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.OrganizationMapper;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import itmo.is.model.OrganizationType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationDao organizationDao;
    private final OrganizationMapper organizationMapper;
    private final CoordinatesService coordinatesService;
    private final AddressService addressService;

    @Transactional(readOnly = true)
    public OrganizationResponse findById(Long id) {
        Organization organization = getById(id);
        return organizationMapper.toResponse(organization);
    }

    public OrganizationResponse save(OrganizationRequest request) {
        Organization organization = resolve(request);
        organizationDao.save(organization);
        return organizationMapper.toResponse(organization);
    }

    public OrganizationResponse update(Long id, OrganizationRequest request) {
        Organization oldOrganization = getById(id);
        Organization newOrganization = resolve(request);
        updateOrganization(oldOrganization, newOrganization);
        return organizationMapper.toResponse(oldOrganization);
    }

    public void removeById(Long id) {
        Organization organization = getById(id);
        organizationDao.remove(organization);
    }

    private Organization getById(Long id) {
        Organization organization = organizationDao.findById(id);
        if (organization == null) {
            throw new ResourceNotFoundException("organization.id", id);
        }
        return organization;
    }

    private void updateOrganization(Organization oldOrganization, Organization newOrganization) {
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

    private Organization resolve(OrganizationRequest request) {
        Coordinates coordinates = coordinatesService.resolve(request.coordinates());
        Address officialAddress = addressService.resolve(request.officialAddress());
        Address postalAddress = addressService.resolve(request.postalAddress());
        return organizationMapper.toEntity(request, coordinates, officialAddress, postalAddress);
    }

    public OrganizationFilterResponse findAll(OrganizationFilter filter) {
        List<Organization> organizations = organizationDao.findAll(filter);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        Long totalElements = organizationDao.count(filter);
        int totalPages = totalElements == 0 ? 0 : Math.toIntExact((totalElements + filter.size() - 1) / filter.size());
        return organizationMapper.toFilterResponse(response, totalElements, totalPages, filter.page(), filter.size());
    }

    public List<RatingGroupResponse> findRatingGroups() {
        return organizationDao.findRatingGroups();
    }

    public long findRatingLess(double rating) {
        return organizationDao.findRatingLess(rating);
    }

    public List<OrganizationResponse> findTypeGreater(OrganizationType type) {
        List<Organization> organizations = organizationDao.findTypeGreater(type);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

    public List<OrganizationResponse> findWithTopTurnover() {
        List<Organization> organizations = organizationDao.findWithTopTurnover(5);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

    public List<OrganizationResponse> changeAddressOfTwoLargest(UpdateOrganizationAddressRequest request) {
        Address address = addressService.resolve(request.getAddress());
        List<Organization> organizations = organizationDao.findWithTopTurnover(2);
        List<OrganizationResponse> response = new ArrayList<>();
        for (Organization organization : organizations) {
            switch (request.getTarget()){
                case POSTAL -> organization.setPostalAddress(address);
                case OFFICIAL -> organization.setOfficialAddress(address);
            }
            response.add(organizationMapper.toResponse(organization));
        }
        return response;
    }

}
