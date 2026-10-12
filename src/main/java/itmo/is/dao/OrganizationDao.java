package itmo.is.dao;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.dto.response.RatingGroupResponse;
import itmo.is.model.Address;
import itmo.is.model.Organization;
import itmo.is.model.OrganizationType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class OrganizationDao {
    @PersistenceContext
    private EntityManager em;
    public Organization findById(Long id) {
        return em.createQuery(
                "SELECT o FROM Organization o WHERE o.id = :id",
                Organization.class)
                .setParameter("id", id)
                .getSingleResult();
    }

    public void remove(Organization organization) {
        em.remove(organization);
    }

    public void save(Organization organization) {
        em.persist(organization);
    }

    public List<RatingGroupResponse> findRatingGroups() {
        List<Object[]> result = em.createQuery(
                "SELECT o.rating, COUNT(o) FROM Organization o GROUP BY o.rating",
                Object[].class).getResultList();
        List<RatingGroupResponse> ratingGroups = new ArrayList<>();
        for (Object[] row : result) {
            ratingGroups.add(new RatingGroupResponse((Double) row[0], (Long) row[1]));
        }
        return ratingGroups;
    }

    public long findRatingLess(double rating) {
        return em.createQuery(
                "SELECT COUNT(o) FROM Organization o WHERE o.rating < :rating",
                Long.class)
                .setParameter("rating", rating).getSingleResult();
    }

    public List<Organization> findTypeGreater(OrganizationType type) {
        List<OrganizationType> greater = Arrays.stream(OrganizationType.values())
                .filter(t -> t.compareTo(type) > 0)
                .toList();
        return em.createQuery("""
                SELECT o FROM Organization o
                JOIN FETCH o.coordinates
                LEFT JOIN FETCH o.officialAddress oa
                LEFT JOIN FETCH oa.town
                JOIN FETCH o.postalAddress pa
                LEFT JOIN FETCH pa.town
                WHERE o.type IN :types""", Organization.class).setParameter("types", greater).getResultList();
    }

    public List<Organization> findWithTopTurnover(int limit) {
        return em.createQuery("""
                SELECT o FROM Organization o
                JOIN FETCH o.coordinates
                LEFT JOIN FETCH o.officialAddress oa
                LEFT JOIN FETCH oa.town
                JOIN FETCH o.postalAddress pa
                LEFT JOIN FETCH pa.town
                ORDER BY o.annualTurnover, o.id desc""", Organization.class).setMaxResults(limit).getResultList();
    }

    public List<Organization> findAll() {
        return em.createQuery("SELECT o FROM Organization o", Organization.class).getResultList();
    }


    public List<Organization> findAll(OrganizationFilter filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Organization> q = cb.createQuery(Organization.class);
        Root<Organization> root = q.from(Organization.class);

        root.fetch("coordinates", JoinType.LEFT);

        Fetch<Organization, Address> officialAddressFetch = root.fetch("officialAddress", JoinType.LEFT);
        Join<Organization, Address> officialAddress = (Join<Organization, Address>) officialAddressFetch;
        officialAddress.fetch("town", JoinType.LEFT);

        Fetch<Organization, Address> postalAddressFetch = root.fetch("postalAddress", JoinType.LEFT);
        Join<Organization, Address> postalAddress = (Join<Organization, Address>) postalAddressFetch;
        postalAddress.fetch("town", JoinType.LEFT);

        addOrderBy(filter, cb, root, q, officialAddress, postalAddress);

        List<Predicate> predicates = buildPredicates(filter, cb, root, officialAddress, postalAddress);
        q.select(root).where(predicates.toArray(new Predicate[0]));
        TypedQuery<Organization> query = em.createQuery(q);

        int offset = filter.page() * filter.size();
        query.setFirstResult(offset).setMaxResults(filter.size());

        return query.getResultList();
    }

    public Long count(OrganizationFilter filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> q = cb.createQuery(Long.class);
        Root<Organization> root = q.from(Organization.class);
        Join<Organization, Address> officialAddress = root.join("officialAddress", JoinType.LEFT);
        Join<Organization, Address> postalAddress = root.join("postalAddress");
        List<Predicate> predicates = buildPredicates(filter, cb, root, officialAddress, postalAddress);
        q.select(cb.count(root)).where(predicates);
        return em.createQuery(q).getSingleResult();
    }

    private void addOrderBy(OrganizationFilter filter,
                            CriteriaBuilder cb,
                            Root<Organization> root,
                            CriteriaQuery<Organization> q,
                            Join<Organization, Address> officialAddress,
                            Join<Organization, Address> postalAddress) {
        String sort = filter.sort();
        if (sort == null || sort.isBlank()) {
            q.orderBy(cb.asc(root.get("id")));
            return;
        }

        String[] param = sort.split(",");
        String field = param[0].trim();
        String direction = param.length > 1 ? param[1].trim().toLowerCase() : "asc";

        Path<?> sortPath = switch (field) {
            case "id", "name", "creationDate", "annualTurnover",
                 "employeesCount", "rating", "fullName", "type" -> root.get(field);
            case "officialAddress.street" -> officialAddress.get("street");
            case "postalAddress.street" -> postalAddress.get("street");
            default -> throw new IllegalArgumentException("Нельзя сортировать по полю: " + field);
        };
        Order order = switch (direction) {
            case "asc" -> cb.asc(sortPath);
            case "desc" -> cb.desc(sortPath);
            default -> throw new IllegalArgumentException("Неизвестное направление сортировки: " + direction);
        };
        q.orderBy(order, cb.asc(root.get("id")));
    }

    private List<Predicate> buildPredicates(OrganizationFilter filter,
                                            CriteriaBuilder cb,
                                            Root<Organization> root,
                                            Join<Organization, Address> officialAddress,
                                            Join<Organization, Address> postalAddress) {
        List<Predicate> predicates = new ArrayList<>();
        if (filter.fullName() != null && !filter.fullName().isEmpty()) {
            predicates.add(cb.equal(root.get("fullName"), filter.fullName()));
        }
        if (filter.name() != null && !filter.name().isEmpty()) {
            predicates.add(cb.equal(root.get("name"), filter.name()));
        }
        if (filter.officialAddressStreet() != null && !filter.officialAddressStreet().isEmpty()) {
            predicates.add(cb.equal(officialAddress.get("street"), filter.officialAddressStreet()));
        }
        if (filter.postalAddressStreet() != null && !filter.postalAddressStreet().isEmpty()) {
            predicates.add(cb.equal(postalAddress.get("street"), filter.postalAddressStreet()));
        }
        if (filter.type() != null) {
            predicates.add(cb.equal(root.get("type"), filter.type()));
        }
        return predicates;
    }
}
