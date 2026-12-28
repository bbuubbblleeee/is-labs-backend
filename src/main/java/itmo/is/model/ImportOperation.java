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
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImportStatus status;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Person person;

    @Nullable
    private Integer addedCount;

    @Nullable
    private String fileName;

    @Nullable
    private String objectKey;

    public void succeed(int addedCount, String objectKey) {
        this.addedCount = addedCount;
        this.objectKey = objectKey;
        this.status = ImportStatus.SUCCESS;
    }
}
