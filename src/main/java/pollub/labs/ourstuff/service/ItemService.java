package pollub.labs.ourstuff.service;

import java.util.Arrays;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemFDO;
import pollub.labs.ourstuff.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.repository.RentalRepository;
import org.springframework.transaction.annotation.Transactional;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.domain.Rental;
import pollub.labs.ourstuff.domain.User;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    
    public Item saveItem(Item item, ItemFDO itemUpdateFDO) {

        var itemEdited = false;

        if(item.getLabel() == null
            || !item.getLabel().equals(itemUpdateFDO.getLabel())
        ) {
            item.setLabel(itemUpdateFDO.getLabel());
            itemEdited = true;
        }

        if(item.getPhoto() == null 
            || !Arrays.equals(item.getPhoto(), itemUpdateFDO.getPhoto())
        ) {
            item.setPhoto(itemUpdateFDO.getPhoto());
            itemEdited = true;
        }

        if(item.getDetails() == null
            ||!item.getDetails().equals(itemUpdateFDO.getDetails())
        ) {
            item.setDetails(itemUpdateFDO.getDetails());
            itemEdited = true;
        }

        if( item.getMaxDays() != itemUpdateFDO.getMaxDays()) {
            item.setMaxDays(itemUpdateFDO.getMaxDays());
            itemEdited = true;
        }

        if(item.getStatus() == null
            || !item.getStatus().equals(itemUpdateFDO.getStatus())
        ) {
            item.setStatus(itemUpdateFDO.getStatus());
            itemEdited = true;
        }

        if(!itemEdited) return item;

        try{
            
            return itemRepository.save(item);

        } catch(ObjectOptimisticLockingFailureException ex) {
            return null;
        } catch (DataIntegrityViolationException ex) {
            return null;
        } catch(Exception ex) {
            return null;
        }
    }

    @Transactional
    public Rental bookItem(Item item, User renter) {

        var freshItem = itemRepository
                        .findById(item.getId())
                        .orElseThrow();
        
        if(freshItem.getStatus() != ItemStatus.AVAILABLE) return null;

        var rental = Rental.builder()
                    .item(freshItem)
                    .renter(renter)
                    .build();

        var savedRental = rentalRepository.save(rental);

        freshItem.setStatus(ItemStatus.BOOKED);
        itemRepository.save(freshItem);

        return savedRental;
    }
}
