package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.jspecify.annotations.Nullable;

import java.util.Date;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "BIGSERIAL")
    private long id;

    @NotBlank
    @Column(nullable = false)
    private String name;


    @NotNull
    @Valid
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(nullable = false)
    private Coordinates coordinates;

    @NotNull
    @Column(nullable = false)
    private Date creationDate;

    @Nullable
    @Valid
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "official_address_id", columnDefinition = "BIGINT NULL")
    private Address officialAddress;

    @Positive
    @Column(name = "annual_turnover",
            columnDefinition = "DOUBLE PRECISION NOT NULL CHECK (annual_turnover > 0)")
    private double annualTurnover;

    @Positive
    @Column(name = "employees_count",
            columnDefinition = "BIGINT NOT NULL CHECK (employees_count > 0)")
    private long employeesCount;

    @Nullable
    @Positive
    @Column(columnDefinition = "DOUBLE PRECISION CHECK (rating > 0)")
    private Double rating;

    @NotBlank
    @Size(max = 1118)
    @Column(name = "full_name",
            nullable = false,
            length = 1118)
    private String fullName;

    @Nullable
    @Enumerated(EnumType.STRING)
    @Column
    private OrganizationType type;

    @NotNull
    @Valid
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "postal_address_id",
            nullable = false)
    private Address postalAddress;

    @PrePersist
    void onCreate() {
        this.creationDate = new Date();
    }
}
