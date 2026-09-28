package itmo.is.dao;

import itmo.is.model.Organization;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class OrganizationDao {
    @PersistenceContext
    private EntityManager em;
    public Organization findById(Long id) {
        return em.find(Organization.class, id);
    }
}
