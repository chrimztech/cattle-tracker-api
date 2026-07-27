package zm.ac.unza.cattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cattle", indexes = {
    @Index(name = "idx_cattle_farm_id", columnList = "farm_id"),
    @Index(name = "idx_cattle_registered_by", columnList = "registered_by")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cattle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String cattleId;

    @Column(nullable = false)
    private String owner;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private Double weightKg;

    @Column(nullable = false)
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private HornStatus hornStatus;

    private String farmLocation;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String aiStatus = "PENDING_IMAGES";

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant registeredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id")
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registered_by")
    private User registeredBy;

    @OneToMany(mappedBy = "cattle", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CattleImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "cattle", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<HealthRecord> healthRecords = new ArrayList<>();

    public enum Gender { MALE, FEMALE }
    public enum HornStatus { HORNED, POLLED }
}
