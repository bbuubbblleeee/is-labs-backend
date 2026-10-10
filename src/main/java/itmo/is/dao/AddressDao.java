package itmo.is.dao;

import itmo.is.model.Address;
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
}
