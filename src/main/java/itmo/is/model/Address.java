package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.jspecify.annotations.Nullable;


@Entity
@Table(check = @CheckConstraint(name = "address_positive_id", constraint = "id > 0"))
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    @NotNull
    @Column(nullable = false, columnDefinition = "text")
    private String street;

    @Nullable
    @Valid
    @ManyToOne(fetch = FetchType.LAZY)
    private Location town;
}
