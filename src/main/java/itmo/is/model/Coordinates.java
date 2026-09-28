package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Min(-558)
    @Column(check = @CheckConstraint(name = "check_x_greater_than_minus_559",
            constraint = "x > -559"))
    private long x;

    @NotNull
    @DecimalMin(value = "-999", inclusive = false)
    @Column(nullable = false,
            check = @CheckConstraint(name = "check_y_more_than_minus_999",
            constraint = "y > -999"))
    private Double y;
}
