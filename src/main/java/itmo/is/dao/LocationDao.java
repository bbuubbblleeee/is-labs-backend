package itmo.is.dao;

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
        Location location = em.find(Location.class, id);
        if (location == null) {
            throw new EntityNotFoundException(String.format("Локация с id = %d не была найдена", id));
        }
        return location;
    }
}
