package itmo.is.dao;

import itmo.is.model.Location;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public class LocationDao {
    @PersistenceContext
    private EntityManager em;
    public Location findById(Long id) {
        return em.find(Location.class, id);
    }
}
