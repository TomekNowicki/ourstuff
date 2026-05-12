package pollub.labs.ourstuff.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @Builder.ObtainVia(method = "getId")
    private Long id;

    public static final int NAME_MIN_LENGTH = 3;
    public static final int NAME_MAX_LENGTH = 30;

    @Size(min = NAME_MIN_LENGTH, max = NAME_MAX_LENGTH)
    @Column(nullable = false, unique = true, updatable = false)
    private String name;

    @Column(nullable = false, unique = true) 
    private String email;

    public static final String PASSWORD_EMPTY = "";

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    @Builder.ObtainVia(method = "getSince")
    private Instant since;

    public static final String SINCE_AS_SORT_PROPERTY ="since";
    public static final int PHOTO_WIDTH = 256;
    public static final int PHOTO_HEIGHT = 256;
    public static final String PHOTO_FORMAT = "jpg";
    public static final float PHOTO_QUALITY = 0.4f;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private byte[] photo;
    
    public static final int INFO_MIN_LENGTH = 3;
    public static final int INFO_MAX_LENGHT = 1000;

    @Size(min = INFO_MIN_LENGTH, max = INFO_MAX_LENGHT)
    @Column(nullable = false, length = INFO_MAX_LENGHT)
    private String info;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        this.since = Instant.now();
    }
}