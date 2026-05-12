package pollub.labs.ourstuff.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Builder.ObtainVia(method = "getId")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User owner;

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    @Builder.ObtainVia(method = "getSince")
    private Instant since;

    public static final String SINCE_AS_SORT_PROPERTY = "since";

    public static final int LABEL_MIN_LENGTH = 2;
    public static final int LABEL_MAX_LENGTH = 20;

    @Size(min = LABEL_MIN_LENGTH, max = LABEL_MAX_LENGTH)
    @Column(nullable = false, length = LABEL_MAX_LENGTH)
    private String label;

    public static final int PHOTO_WIDTH = 512;
    public static final int PHOTO_HEIGHT = 512;
    public static final String PHOTO_FORMAT = "jpg";
    public static final float PHOTO_QUALITY = 0.6f;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] photo;

    public static final int DETAILS_MIN_LENGTH = 3;
    public static final int DETAILS_MAX_LENGHT = 1000;

    @Size(min = DETAILS_MIN_LENGTH, max = DETAILS_MAX_LENGHT)
    @Column(length = DETAILS_MAX_LENGHT )
    private String details;

    @Column(nullable = false)
    private byte maxDays;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status;

    public static final String STATUS_AS_SORT_PROPERTY = "status";

    @Version
    @Setter(AccessLevel.NONE)
    @Builder.ObtainVia(method = "getVersion")
    private Long version;

    @PrePersist
    protected void onCreate() {
        this.since = Instant.now();
    }
}
