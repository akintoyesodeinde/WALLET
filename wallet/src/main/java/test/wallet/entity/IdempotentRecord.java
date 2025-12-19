package test.wallet.entity;

import jakarta.persistence.*;
        import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "idempotent_records",
        uniqueConstraints = @UniqueConstraint(columnNames = "idempotencyKey")
)
@Getter
@Setter
@NoArgsConstructor
public class IdempotentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    private LocalDateTime createdAt = LocalDateTime.now();
}
