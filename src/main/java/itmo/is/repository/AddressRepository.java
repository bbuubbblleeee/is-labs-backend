package itmo.is.repository;

import itmo.is.model.Address;
import itmo.is.repository.projection.UsageCount;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {

    @Query("SELECT a FROM Address a LEFT JOIN FETCH a.town ORDER BY a.id ASC")
    List<Address> findAllByOrderByIdAsc();

    @Query("""
            SELECT new itmo.is.repository.projection.UsageCount(a.id, COUNT(o))
            FROM Address a
            LEFT JOIN Organization o ON o.officialAddress = a OR o.postalAddress = a
            GROUP BY a.id
            """)
    List<UsageCount> countUsages();

    @Query("""
            SELECT COUNT(o) FROM Organization o
            WHERE o.officialAddress.id = :id OR o.postalAddress.id = :id
            """)
    long countUsagesById(Long id);

    @Modifying
    @Query("UPDATE Organization o SET o.officialAddress = :to WHERE o.officialAddress = :from")
    void rebindOfficialAddress(Address from, Address to);

    @Modifying
    @Query("UPDATE Organization o SET o.postalAddress = :to WHERE o.postalAddress = :from")
    void rebindPostalAddress(Address from, Address to);

    default void rebind(Address from, Address to) {
        rebindOfficialAddress(from, to);
        rebindPostalAddress(from, to);
    }
}
