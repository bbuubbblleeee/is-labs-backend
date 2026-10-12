package itmo.is.dao;

import itmo.is.model.Coordinates;
import itmo.is.model.Location;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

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
}
