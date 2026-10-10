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

    public void remove(Organization organization) {
        em.remove(organization);
    }

    public void save(Organization organization) {
        em.persist(organization);
    }

//    public void update(Organization organization) {
//        em.merge(organization);
//    }

//    public List<Organization> findAll() {
//        em.fin
//    }

}
