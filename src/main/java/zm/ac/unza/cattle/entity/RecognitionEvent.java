package zm.ac.unza.cattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "recognition_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RecognitionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String submittedByUserId;

    private String imageFilename;

    private String matchedCattleId;

    private String predictedTag;

    private Double confidence;

    @Column(length = 30, nullable = false)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String topMatchesJson;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
