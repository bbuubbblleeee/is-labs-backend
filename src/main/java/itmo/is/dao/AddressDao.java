package itmo.is.dao;

import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import itmo.is.model.Organization;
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

    public void rebind(Address from, Address to) {
        em.createQuery("UPDATE Organization o SET o.officialAddress = :to WHERE o.officialAddress = :from")
                .setParameter("from", from).setParameter("to", to).executeUpdate();
        em.createQuery("UPDATE Organization o SET o.postalAddress = :to WHERE o.postalAddress = :from")
                .setParameter("from", from).setParameter("to", to).executeUpdate();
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

    public long countUsage(Long id) {
        return em.createQuery("""
            SELECT COUNT(o)
            FROM Organization o
            WHERE o.officialAddress.id = :addressId or o.postalAddress.id = :addressId
            """, Long.class)
                .setParameter("addressId", id).getSingleResult();
    }



    public void remove(Address address) {
        em.remove(address);
    }
}
