package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.jspecify.annotations.Nullable;


@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "addr_seq_gen")
    @SequenceGenerator(
            name = "addr_seq_gen",
            sequenceName = "address_seq",
            initialValue = 1,
            allocationSize = 1
    )
    @Column(columnDefinition = "BIGINT CHECK (id > 0)")
    private long id;

    @NotNull
    @Column(columnDefinition = "TEXT NOT NULL")
    private String street;

    @Nullable
    @Valid
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(columnDefinition = "BIGINT NULL")
    private Location town;
}
