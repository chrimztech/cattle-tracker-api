package zm.ac.unza.cattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "dipping_records", indexes = @Index(name = "idx_dipping_records_cattle_id", columnList = "cattle_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DippingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cattle_id", nullable = false)
    private Cattle cattle;

    @Column(nullable = false)
    private LocalDate dippingDate;

    @Column(nullable = false)
    private String chemicalUsed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Method method;

    private String performedBy;
    private Double cost;
    private LocalDate nextDueDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public enum Method { SPRAY, PLUNGE_DIP, POUR_ON, INJECTION }
}
