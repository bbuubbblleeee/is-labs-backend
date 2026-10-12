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
public class CoordinatesDao {
    @PersistenceContext
    private EntityManager em;
    public Coordinates findById(Long id) {
        return em.find(Coordinates.class, id);
    }

    public void save(Coordinates coordinates) {
        em.persist(coordinates);
    }

    public List<Coordinates> findAll() {
        return em.createQuery("SELECT c FROM Coordinates c ORDER BY c.id", Coordinates.class)
                .getResultList();
    }

    public Map<Long, Long> countUsages() {
        List<Object[]> rows = em.createQuery(
                "SELECT o.coordinates.id, COUNT(o) FROM Organization o GROUP BY o.coordinates.id",
                Object[].class).getResultList();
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
            WHERE o.coordinates.id = :coordinatesId
            """, Long.class)
                .setParameter("coordinatesId", id).getSingleResult();
    }


    public void remove(Coordinates coordinates) {
        em.remove(coordinates);
    }

    public void rebind(Coordinates from, Coordinates to) {
        em.createQuery("UPDATE Organization o SET o.coordinates = :to WHERE o.coordinates = :from")
                .setParameter("from", from).setParameter("to", to).executeUpdate();
    }

}
