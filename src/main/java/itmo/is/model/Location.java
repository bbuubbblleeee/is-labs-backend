package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(check = @CheckConstraint(name = "location_positive_id", constraint = "id > 0"))
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    @NotNull
    @Column(nullable = false)
    private Integer x;

    @Column(nullable = false)
    private float y;

    @Column(nullable = false)
    private long z;
}
