package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "loc_seq_gen")
    @SequenceGenerator(
            name = "loc_seq_gen",
            sequenceName = "location_seq",
            initialValue = 1,
            allocationSize = 1
    )
    @Column(columnDefinition = "BIGINT CHECK (id > 0)")
    private long id;

    @NotNull
    @Column(nullable = false)
    private Integer x;

    @Column(nullable = false)
    private float y;

    @Column(nullable = false)
    private long z;
}
