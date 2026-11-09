package itmo.is.repository;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.model.Address;
import itmo.is.model.Organization;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class OrganizationSpecifications {
    private OrganizationSpecifications() {
    }

    public static Specification<Organization> byFilter(OrganizationFilter filter) {
        return (root, query, cb) -> {
            Join<Organization, Address> officialAddress;
            Join<Organization, Address> postalAddress;
            if (isCountQuery(query)) {
                officialAddress = root.join("officialAddress", JoinType.LEFT);
                postalAddress = root.join("postalAddress", JoinType.LEFT);
            } else {
                root.fetch("coordinates", JoinType.LEFT);
                officialAddress = fetchAddressWithTown(root, "officialAddress");
                postalAddress = fetchAddressWithTown(root, "postalAddress");
            }

            List<Predicate> predicates = new ArrayList<>();
            if (hasText(filter.name())) {
                predicates.add(cb.equal(root.get("name"), filter.name()));
            }
            if (hasText(filter.fullName())) {
                predicates.add(cb.equal(root.get("fullName"), filter.fullName()));
            }
            if (filter.type() != null) {
                predicates.add(cb.equal(root.get("type"), filter.type()));
            }
            if (hasText(filter.officialAddressStreet())) {
                predicates.add(cb.equal(officialAddress.get("street"), filter.officialAddressStreet()));
            }
            if (hasText(filter.postalAddressStreet())) {
                predicates.add(cb.equal(postalAddress.get("street"), filter.postalAddressStreet()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }


    @SuppressWarnings("unchecked")
    private static Join<Organization, Address> fetchAddressWithTown(Root<Organization> root, String attribute) {
        Join<Organization, Address> address =
                (Join<Organization, Address>) root.<Organization, Address>fetch(attribute, JoinType.LEFT);
        address.fetch("town", JoinType.LEFT);
        return address;
    }

    private static boolean isCountQuery(CriteriaQuery<?> query) {
        Class<?> resultType = query.getResultType();
        return resultType == Long.class || resultType == long.class;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
