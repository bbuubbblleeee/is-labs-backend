package itmo.is.dao;

import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public List<Address> findAllWithTown() {
        return em.createQuery(
                "SELECT a FROM Address a LEFT JOIN FETCH a.town ORDER BY a.id",
                Address.class).getResultList();
    }

    public Map<Long, Long> countUsages() {
        List<Object[]> rows = em.createQuery("""
            SELECT a.id, COUNT(o)
            FROM Address a
            LEFT JOIN Organization o
                ON o.officialAddress = a OR o.postalAddress = a
            GROUP BY a.id
            """, Object[].class).getResultList();
        Map<Long, Long> result = new HashMap<>();
        for (Object[] r : rows) {
            result.put((Long) r[0], (Long) r[1]);
        }
        return result;
    }
}
