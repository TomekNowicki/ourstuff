package pollub.labs.ourstuff.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "rental")
@Getter
@NoArgsConstructor
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false, updatable = false)
    private Item item;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="user_id", nullable = false, updatable = false)
    private User renter;

    @Column(nullable = false, updatable = false)
    private Instant booking;

    @Column
    private Instant cancellation;

    @Column
    private Instant pickUp;

    @Column
    private Instant dropOff;

    @Version
    private Long version;

    @Builder(builderMethodName = "builder")
    public Rental(Item item, User renter) {

        this.id = null;
        this.item = item;
        this.renter = renter;
        this.booking = Instant.now();
        this.cancellation = null;
        this.pickUp = null;
        this.dropOff = null;
        this.version = null;
    }


    public boolean isBooked() {

        return cancellation == null && pickUp == null && dropOff == null;
    }

    public boolean isPickedUp() {

        return cancellation == null && pickUp != null && dropOff == null;
    }

    public boolean isCancelled() {

        return cancellation != null && pickUp == null && dropOff == null;
    }

    public boolean isCompleted() {

        return cancellation == null && pickUp != null && dropOff != null;
    }

    public void markCancelled() {

        if(isBooked()) cancellation = Instant.now();
        else throw new IllegalStateException();

    }

    public void markPickUp() {
        
        if(isBooked()) pickUp = Instant.now();
        else throw new IllegalStateException();
    }

    public void markDropOff() {

        if(isPickedUp()) dropOff = Instant.now();
        else throw new IllegalStateException();
    }
}