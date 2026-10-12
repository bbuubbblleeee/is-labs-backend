package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "coord_seq_gen")
    @SequenceGenerator(
            name = "coord_seq_gen",
            sequenceName = "coordinates_seq",
            initialValue = 1,
            allocationSize = 1
    )
    @Column(columnDefinition = "BIGINT CHECK (id > 0)")
    private long id;

    @Min(-558)
    @Column(columnDefinition = "BIGINT NOT NULL CHECK (x > -559)")
    private long x;

    @NotNull
    @DecimalMin(value = "-999", inclusive = false)
    @Column(columnDefinition = "DOUBLE PRECISION NOT NULL CHECK (y > -999)")
    private Double y;
}
