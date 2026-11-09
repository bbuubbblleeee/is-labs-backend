package itmo.is.repository;

import itmo.is.model.Location;
import itmo.is.repository.projection.UsageCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {

    @Query("""
            SELECT new itmo.is.repository.projection.UsageCount(a.town.id, COUNT(a))
            FROM Address a
            WHERE a.town IS NOT NULL
            GROUP BY a.town.id
            """)
    List<UsageCount> countUsages();

    @Modifying
    @Query("UPDATE Address a SET a.town = NULL WHERE a.town = :town")
    void clearTownReferences(Location town);
}
