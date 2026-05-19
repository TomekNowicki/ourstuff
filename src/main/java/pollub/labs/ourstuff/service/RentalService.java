package pollub.labs.ourstuff.service;

import java.util.List;
import org.springframework.stereotype.Service;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.domain.Rental;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.repository.ItemRepository;
import pollub.labs.ourstuff.repository.RentalRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.*;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<Rental> getActiveBookingsMadeBy(User user) {

        var bookings = rentalRepository.findActiveBookingsBy(user);

        bookings.forEach(booking -> {
            booking.getItem().getPhoto();
            booking.getItem().getOwner().getPhoto();
        });

        return bookings;
    }

    @Transactional
    public List<Rental> getActiveBookingsMadeFor(User user) {

        var bookings = rentalRepository.findAllActiveBookings()
         .stream()
         .filter(booking ->
            booking.getItem().getOwner().getId() == user.getId()
         )
         .toList();

        bookings.forEach(booking -> { 
            booking.getItem().getPhoto();
            booking.getRenter().getPhoto();
        });

        return bookings;
    }

    @Transactional(readOnly = true)
    public List<Rental> getActiveRentalsMadeBy(User user) {

        var rentals = rentalRepository.findActiveRentalsBy(user);

        rentals.forEach(rental -> {
            rental.getItem().getPhoto();
            rental.getItem().getOwner().getPhoto();
        });

        return rentals;
    }

    @Transactional(readOnly = true)
    public User getUserWhoBookedBy(Item item) {

        List<Rental> bookings
            = rentalRepository.findAllActiveBookingsBy(item);

        if(bookings.isEmpty()) return null;
        if(bookings.size() != 1) throw new IllegalStateException();

        bookings.getFirst().getRenter().getPhoto();
        return bookings.getFirst().getRenter();
    }

    @Transactional(readOnly = true)
    public User getUserWhoBorrowedBy(Item item) {
        
        List<Rental> borrows
            = rentalRepository.findAllActiveRentalsBy(item);

        if(borrows.isEmpty()) return null;
        if(borrows.size() != 1) throw new IllegalStateException();
        
        borrows.getFirst().getRenter().getPhoto();
        return borrows.getFirst().getRenter();
    }

    @Transactional(readOnly = true)
    public List<Rental> getActiveLendingsMadeBy(User user) {

        var lendings = rentalRepository.findAllActiveRentals()
         .stream()
         .filter(rental ->
           rental.getItem().getOwner().getId() == user.getId()
         )
         .toList();

        lendings.forEach(lending -> {
            lending.getItem().getPhoto();
            lending.getRenter().getPhoto();
        });

        return lendings;
    }

    @Transactional
    public Rental cancelBooking(Rental rental) {

        var freshRental = rentalRepository
                           .findById(rental.getId())
                           .orElseThrow();
        
        var freshItem = itemRepository
                         .findById(freshRental.getItem().getId())
                         .orElseThrow();

        freshRental.markCancelled();
        freshItem.setStatus(ItemStatus.AVAILABLE);

        itemRepository.save(freshItem);
        return rentalRepository.save(freshRental);
    }

    @Transactional
    public Rental pickUpItem(Rental rental) {

        var freshRental = rentalRepository
                           .findById(rental.getId())
                           .orElseThrow();

        var freshItem = itemRepository
                          .findById(freshRental.getItem().getId())
                          .orElseThrow();

        freshRental.markPickUp();
        freshItem.setStatus(ItemStatus.RENTED);

        itemRepository.save(freshItem);
        return rentalRepository.save(freshRental);
    }

    @Transactional
    public Rental dropOffItem(Rental rental) {

        var freshRental = rentalRepository
                           .findById(rental.getId())
                           .orElseThrow();
        
        var freshItem = itemRepository
                         .findById(freshRental.getItem().getId())
                         .orElseThrow();

        freshRental.markDropOff();
        freshItem.setStatus(ItemStatus.AVAILABLE);

        itemRepository.save(freshItem);
        return rentalRepository.save(freshRental);
    }
}