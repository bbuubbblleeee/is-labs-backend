package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "BIGSERIAL")
    private long id;

    @Min(-558)
    @Column(columnDefinition = "BIGINT CHECK (x > -559)")
    private long x;

    @NotNull
    @DecimalMin(value = "-999", inclusive = false)
    @Column(nullable = false,
            columnDefinition = "BIGINT CHECK (x > -999)")
    private Double y;
}
