package itmo.is.repository;

import itmo.is.model.Organization;
import itmo.is.model.OrganizationType;
import itmo.is.dto.response.RatingGroupResponse;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long>,
        JpaSpecificationExecutor<Organization> {

    @Override
    @EntityGraph("Organization.details")
    Page<Organization> findAll(Specification<Organization> spec, Pageable pageable);

    @EntityGraph("Organization.details")
    Optional<Organization> findWithRelationsById(Long id);

    @EntityGraph("Organization.details")
    List<Organization> findByTypeInOrderByIdAsc(Collection<OrganizationType> types);

    @EntityGraph("Organization.details")
    List<Organization> findByOrderByAnnualTurnoverDescIdAsc(Limit limit);

    long countByRatingLessThan(double rating);

    @Query("""
            SELECT new itmo.is.dto.response.RatingGroupResponse(o.rating, COUNT(o))
            FROM Organization o
            GROUP BY o.rating
            ORDER BY o.rating
            """)
    List<RatingGroupResponse> findRatingGroups();

    boolean existsByFullName(String fullName);

    boolean existsByFullNameAndIdNot(String fullName, Long id);

    boolean existsByCoordinatesId(Long id);

    boolean existsByOfficialAddressIdOrPostalAddressId(Long officialId, Long postalId);
}
