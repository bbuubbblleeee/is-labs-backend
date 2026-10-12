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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "org_seq_gen")
    @SequenceGenerator(
            name = "org_seq_gen",
            sequenceName = "organization_seq",
            initialValue = 1,
            allocationSize = 1
    )
    @Column(columnDefinition = "BIGINT CHECK (id > 0)")
    private long id;

    @NotBlank
    @Column(columnDefinition = "TEXT NOT NULL CHECK (length(trim(name)) > 0)")
    private String name;


    @NotNull
    @Valid
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(nullable = false)
    private Coordinates coordinates;

    @NotNull
    @Column(nullable = false, updatable = false)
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
            columnDefinition = "varchar(1118) NOT NULL CHECK (length(trim(full_name)) > 0)")
    private String fullName;

    @Nullable
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(32) CHECK (type IN ('COMMERCIAL', 'TRUST', 'OPEN_JOINT_STOCK_COMPANY'))")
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
