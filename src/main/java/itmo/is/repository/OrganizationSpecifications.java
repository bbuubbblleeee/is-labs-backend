package itmo.is.repository;

import itmo.is.dto.request.OrganizationFilter;
import itmo.is.model.Organization;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public final class OrganizationSpecifications {
    private OrganizationSpecifications() {
    }

    public static Specification<Organization> byFilter(OrganizationFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(filter.name())) {
                predicates.add(cb.equal(root.get("name"), filter.name()));
            }
            if (StringUtils.hasText(filter.fullName())) {
                predicates.add(cb.equal(root.get("fullName"), filter.fullName()));
            }
            if (filter.type() != null) {
                predicates.add(cb.equal(root.get("type"), filter.type()));
            }
            if (StringUtils.hasText(filter.officialAddressStreet())) {
                predicates.add(cb.equal(root.join("officialAddress", JoinType.LEFT).get("street"),
                        filter.officialAddressStreet()));
            }
            if (StringUtils.hasText(filter.postalAddressStreet())) {
                predicates.add(cb.equal(root.join("postalAddress", JoinType.LEFT).get("street"),
                        filter.postalAddressStreet()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}
