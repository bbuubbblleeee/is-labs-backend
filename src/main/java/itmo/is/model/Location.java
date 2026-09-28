package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull
    @Column(nullable = false)
    private Integer x;

    @Column
    private float y;

    @Column
    private long z;
}
