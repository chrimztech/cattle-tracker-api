package zm.ac.unza.cattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "breeding_records", indexes = @Index(name = "idx_breeding_records_cattle_id", columnList = "cattle_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BreedingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cattle_id", nullable = false)
    private Cattle cattle;

    @Column(nullable = false)
    private LocalDate breedingDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Method method;

    private LocalDate expectedCalvingDate;
    private LocalDate actualCalvingDate;

    private String sireId;
    private String sireBreed;
    private Integer offspringCount;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Cattle.Gender offspringGender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private Outcome outcome = Outcome.PENDING;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public enum Method { NATURAL, ARTIFICIAL_INSEMINATION }
    public enum Outcome { PENDING, SUCCESS, FAILED, MISCARRIAGE }
}
