package itmo.is.repository;

import itmo.is.model.Coordinates;
import itmo.is.repository.projection.UsageCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CoordinatesRepository extends JpaRepository<Coordinates, Long> {

    @Query("""
            SELECT new itmo.is.repository.projection.UsageCount(o.coordinates.id, COUNT(o))
            FROM Organization o
            GROUP BY o.coordinates.id
            """)
    List<UsageCount> countUsages();

    @Query("SELECT COUNT(o) FROM Organization o WHERE o.coordinates.id = :id")
    long countUsagesById(Long id);

    @Modifying
    @Query("UPDATE Organization o SET o.coordinates = :to WHERE o.coordinates = :from")
    void rebind(Coordinates from, Coordinates to);
}
