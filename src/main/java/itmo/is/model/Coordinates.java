package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import lombok.*;

@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(check = {
        @CheckConstraint(name = "coordinates_positive_id", constraint = "id > 0"),
        @CheckConstraint(name = "coordinates_min_x", constraint = "x > -559"),
        @CheckConstraint(name = "coordinates_min_y", constraint = "y > -999")
})
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    @Min(-558)
    @Column(nullable = false)
    private long x;

    @NotNull
    @DecimalMin(value = "-999", inclusive = false)
    @Column(nullable = false)
    private Double y;
}
