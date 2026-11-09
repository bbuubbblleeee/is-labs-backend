package itmo.is.repository;

import itmo.is.model.Organization;
import itmo.is.model.OrganizationType;
import itmo.is.repository.projection.RatingGroup;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long>,
        JpaSpecificationExecutor<Organization> {

    @FetchOrganizationRelations
    @Query("SELECT o FROM Organization o WHERE o.id = :id")
    Optional<Organization> findWithRelationsById(Long id);

    @FetchOrganizationRelations
    @Query("SELECT o FROM Organization o WHERE o.type IN :types ORDER BY o.id")
    List<Organization> findByTypeIn(Collection<OrganizationType> types);

    @FetchOrganizationRelations
    @Query("SELECT o FROM Organization o ORDER BY o.annualTurnover DESC, o.id")
    List<Organization> findTopByAnnualTurnover(Limit limit);

    long countByRatingLessThan(double rating);

    @Query("""
            SELECT new itmo.is.repository.projection.RatingGroup(o.rating, COUNT(o))
            FROM Organization o
            GROUP BY o.rating
            ORDER BY o.rating
            """)
    List<RatingGroup> findRatingGroups();

    @Query("SELECT COUNT(o) FROM Organization o WHERE o.fullName = :fullName")
    long countByFullName(String fullName);

    @Query("SELECT COUNT(o) FROM Organization o WHERE o.fullName = :fullName AND o.id <> :id")
    long countByFullNameAndIdNot(String fullName, Long id);

    default boolean existsByFullName(String fullName) {
        return countByFullName(fullName) > 0;
    }

    default boolean existsByFullNameAndIdNot(String fullName, Long id) {
        return countByFullNameAndIdNot(fullName, id) > 0;
    }
}
