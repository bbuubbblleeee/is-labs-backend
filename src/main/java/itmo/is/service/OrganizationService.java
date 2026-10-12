package itmo.is.service;

import itmo.is.dao.OrganizationDao;
import itmo.is.exception.ResourceNotFoundException;
import itmo.is.mapper.OrganizationMapper;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.model.Organization;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationDao organizationDao;
    private final OrganizationMapper organizationMapper;

    @Transactional(readOnly = true)
    public OrganizationResponse getById(Long id) {
        Organization organization = findById(id);
        return organizationMapper.toResponse(organization);
    }

    public OrganizationResponse save(OrganizationRequest request) {
        Organization organization = organizationMapper.toEntity(request);
        organizationDao.save(organization);
        return organizationMapper.toResponse(organization);
    }

    public OrganizationResponse update(Long id, OrganizationRequest request) {
        Organization oldOrganization = findById(id);
        Organization newOrganization = organizationMapper.toEntity(request);
        updateOrganization(oldOrganization, newOrganization);
        return organizationMapper.toResponse(oldOrganization);
    }

    public void removeById(Long id) {
        Organization organization = findById(id);
        organizationDao.remove(organization);
    }

    private Organization findById(Long id) {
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

}
