package itmo.is.dao;

import itmo.is.model.Address;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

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

//    public List<Address> findAll() {
//        List<Address> rows = em.createQuery(
//                        "SELECT o.officialAddress, COUNT(o) FROM Organization o GROUP BY o.officialAddress.id",
//                        Address[].class)
//                .getResultList();
//    }
}
