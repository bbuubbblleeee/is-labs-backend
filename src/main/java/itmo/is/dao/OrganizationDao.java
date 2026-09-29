package itmo.is.dao;

import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class OrganizationDao {
    @PersistenceContext
    private EntityManager em;
    public Organization findById(Long id) {
        Organization organization = em.find(Organization.class, id);
        if (organization == null) {
            throw new EntityNotFoundException(String.format("Организация с id = %d не была найдена", id));
        }
        return organization;
    }
}
