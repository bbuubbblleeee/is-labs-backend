package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import lombok.*;
import org.jspecify.annotations.Nullable;

import java.util.Date;

@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(check = {
        @CheckConstraint(name = "organization_positive_id", constraint = "id > 0"),
        @CheckConstraint(name = "organization_nonblank_name", constraint = "length(trim(name)) > 0"),
        @CheckConstraint(name = "organization_positive_turnover", constraint = "annual_turnover > 0"),
        @CheckConstraint(name = "organization_positive_employees_count", constraint = "employees_count > 0"),
        @CheckConstraint(name = "organization_positive_rating", constraint = "rating > 0"),
        @CheckConstraint(name = "organization_nonblank_full_name", constraint = "length(trim(full_name)) > 0")
})
@NamedEntityGraph(name = "Organization.details",
        attributeNodes = {
                @NamedAttributeNode("coordinates"),
                @NamedAttributeNode(value = "officialAddress", subgraph = "address"),
                @NamedAttributeNode(value = "postalAddress", subgraph = "address")
        },
        subgraphs = @NamedSubgraph(name = "address", attributeNodes = @NamedAttributeNode("town")))
@Getter
@Setter
@NoArgsConstructor
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String name;


    @NotNull
    @Valid
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Coordinates coordinates;

    @NotNull
    @Column(nullable = false, updatable = false)
    private Date creationDate;

    @Nullable
    @Valid
    @ManyToOne(fetch = FetchType.LAZY)
    private Address officialAddress;

    @Positive
    @Column(name = "annual_turnover", nullable = false)
    private double annualTurnover;

    @Positive
    @Column(name = "employees_count", nullable = false)
    private long employeesCount;

    @Nullable
    @Positive
    private Double rating;

    @NotBlank
    @Size(max = 1118)
    @Column(name = "full_name", length = 1118, nullable = false)
    private String fullName;

    @Nullable
    @Enumerated(EnumType.STRING)
    private OrganizationType type;

    @NotNull
    @Valid
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Address postalAddress;

    @PrePersist
    void onCreate() {
        this.creationDate = new Date();
    }
}
