package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.Date;

@Entity
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank
    @Column(nullable = false)
    private String name;


    @NotNull
    @Valid
    @ManyToOne
    @JoinColumn(nullable = false)
    private Coordinates coordinates;

    @NotNull
    @Column(nullable = false)
    private Date creationDate; //Значение этого поля должно генерироваться автоматически


    @Nullable
    @Valid
    @ManyToOne
    @JoinColumn
    private Address officialAddress;

    @Positive
    @Column(check = @CheckConstraint(name = "check_annual_turnover_positive",
                    constraint = "annual_turnover > 0"))
    private double annualTurnover;

    @Positive
    @Column(check = @CheckConstraint(name = "check_employees_count_positive",
            constraint = "employees_count > 0"))
    private long employeesCount;

    @Nullable
    @Positive
    @Column(nullable = true,
            check = @CheckConstraint(name = "check_rating_positive",
                    constraint = "rating > 0"))
    private Double rating;

    @NotBlank
    @Size(max = 1118)
    @Column(nullable = false,
            length = 1118)
    private String fullName;

    @Nullable
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private OrganizationType type;

    @NotNull
    @Valid
    @ManyToOne
    @JoinColumn(nullable = false)
    private Address postalAddress;
}
