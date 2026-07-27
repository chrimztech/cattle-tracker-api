package zm.ac.unza.cattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "cattle_images", indexes = @Index(name = "idx_cattle_images_cattle_id", columnList = "cattle_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CattleImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cattle_id", nullable = false)
    private Cattle cattle;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String contentType;

    @Column(length = 30)
    private String imageType;

    private Long sizeBytes;

    @CreationTimestamp
    private Instant uploadedAt;
}
