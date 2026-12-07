package itmo.is.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.jspecify.annotations.Nullable;

@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ImportOperation {
    @Id
    //todo: мб поменять на GenerationType.IDENTITY, везде глянуть
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "import_seq_gen")
    @SequenceGenerator(name = "import_seq_gen", sequenceName = "import_operation_seq", allocationSize = 1)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImportStatus status;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Person person;

    @Nullable
    private Integer addedCount;
}
