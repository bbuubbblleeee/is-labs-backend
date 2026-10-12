package itmo.is.dao;

import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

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
}
