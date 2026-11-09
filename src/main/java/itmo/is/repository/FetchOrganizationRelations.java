package itmo.is.repository;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.QueryHints;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.eclipse.persistence.config.QueryHints.LEFT_FETCH;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@QueryHints({
        @QueryHint(name = LEFT_FETCH, value = "o.coordinates"),
        @QueryHint(name = LEFT_FETCH, value = "o.officialAddress"),
        @QueryHint(name = LEFT_FETCH, value = "o.officialAddress.town"),
        @QueryHint(name = LEFT_FETCH, value = "o.postalAddress"),
        @QueryHint(name = LEFT_FETCH, value = "o.postalAddress.town")
})
public @interface FetchOrganizationRelations {
}
