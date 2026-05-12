package pollub.labs.ourstuff.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.Rental;

@Repository
public interface  RentalRepository extends JpaRepository<Rental, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Rental> findById(Long id);

    long countByRenterAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(User renter);

    default long countActiveBookingsBy(User user) {
        return countByRenterAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(user);
    }

    long countByRenterAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(User renter);

    default long countActiveRentalsBy(User user) {
        return countByRenterAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(user);
    }

    List<Rental> findByRenterAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(User renter);

    default List<Rental> findActiveBookingsBy(User user) {
        return findByRenterAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(user);
    }

    List<Rental> findByRenterAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(User renter);

    default List<Rental> findActiveRentalsBy(User user) {
        return findByRenterAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(user);
    }

    List<Rental> findAllByCancellationIsNullAndPickUpIsNullAndDropOffIsNull();

    default List<Rental> findAllActiveBookings(){
        return findAllByCancellationIsNullAndPickUpIsNullAndDropOffIsNull();
    }

    List<Rental> findAllByCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull();

    default List<Rental> findAllActiveRentals() {
        return findAllByCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull();
    }

    List<Rental> findAllByItemAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(Item item);

    default List<Rental> findAllActiveBookingsBy(Item item) {
        return findAllByItemAndCancellationIsNullAndPickUpIsNullAndDropOffIsNull(item);
    }
    
    List<Rental> findAllByItemAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(Item item);

    default List<Rental> findAllActiveRentalsBy(Item item) {

        return findAllByItemAndCancellationIsNullAndPickUpIsNotNullAndDropOffIsNull(item);
    }
}