package itmo.is.dao;

import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class LocationDao {
    @PersistenceContext
    private EntityManager em;
    public Location findById(Long id) {
        return em.find(Location.class, id);
    }

    public void save(Location location) {
        em.persist(location);
    }

    public List<Location> findAll() {
        return em.createQuery("SELECT l FROM Location l ORDER BY l.id", Location.class)
                .getResultList();
    }

    public Map<Long, Long> countUsages() {
        List<Object[]> rows = em.createQuery(
                "SELECT a.town.id, COUNT(a) FROM Address a GROUP BY a.town.id",
                Object[].class).getResultList();
        Map<Long, Long> result = new HashMap<>();
        for (Object[] r : rows) {
            result.put((Long) r[0], (Long) r[1]);
        }
        return result;
    }

    public void remove(Location location) {
        em.remove(location);
    }

    public void clearTownReferences(Location location) {
        em.createQuery("UPDATE Address a SET a.town = NULL WHERE a.town = :town")
                .setParameter("town", location)
                .executeUpdate();
    }
}
