package itmo.is.dao;

import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class AddressDao {
    @PersistenceContext
    private EntityManager em;
    public Address findById(Long id) {
        return em.find(Address.class, id);
    }

    public void save(Address address) {
        em.persist(address);
    }
}
