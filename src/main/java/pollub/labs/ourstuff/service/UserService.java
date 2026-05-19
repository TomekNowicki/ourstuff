package pollub.labs.ourstuff.service;

import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserFDO;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import pollub.labs.ourstuff.domain.Rental;
import pollub.labs.ourstuff.repository.ItemRepository;
import pollub.labs.ourstuff.repository.RentalRepository;
import pollub.labs.ourstuff.config.RuleConfiguration;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final RuleConfiguration ruleConfiguration;
    
    
    public User addNewUser(UserFDO newUserFDO, UserRole userRole) {

        if(userRole != UserRole.ADMIN && userRole != UserRole.STANDARD) {
            throw new IllegalArgumentException();
        }

        try{
            
            return userRepository.save(

                User.builder()
                 .name(newUserFDO.getName())
                 .email(newUserFDO.getEmail())
                 .phone(newUserFDO.getPhone())
                 .password(passwordEncoder.encode(newUserFDO.getPassword()))
                 .photo(newUserFDO.getPhoto())
                 .info(newUserFDO.getInfo())
                 .role(userRole)
                 .build()
            );

        } catch(ObjectOptimisticLockingFailureException ex) {
            return null;
        } catch (DataIntegrityViolationException ex) {
            return null;
        } catch(Exception ex) {
            return null;
        }
    }

    public User updateUser(User user, UserFDO userUpdateFDO) {
    
        var userEdited = false;

        if(!userUpdateFDO.getPassword().equals(User.PASSWORD_EMPTY)) {
            user.setPassword(passwordEncoder.encode(userUpdateFDO.getPassword()));
            userEdited = true;
        }

        if(!Arrays.equals(user.getPhoto(), userUpdateFDO.getPhoto())){
            user.setPhoto(userUpdateFDO.getPhoto());
            userEdited = true;
        }

        if(!user.getInfo().equals(userUpdateFDO.getInfo())){
            user.setInfo(userUpdateFDO.getInfo());
            userEdited = true;
        }

        if(!userEdited) return user;

        try{
            return userRepository.save(user);

        } catch(ObjectOptimisticLockingFailureException ex) {
            return null;
        } catch (DataIntegrityViolationException ex) {
            return null;
        } catch(Exception ex) {
            return null;                
        }
    }

    @Transactional(readOnly = false)
    public User changePassword(User user, String newPassword) {
    
        var freshUser = userRepository.findById(user.getId()).orElseThrow();
        freshUser.setPassword(passwordEncoder.encode(newPassword));
    
        return freshUser;
    }


    @Transactional(readOnly = true)
    public boolean hasBookingRights(User user) {

        if(
            itemRepository.countActiveItemsBy(user) < 
            ruleConfiguration.minDaysLoan()
        ){
            return false;
        }

        var bookingsCount
            = rentalRepository.countActiveBookingsBy(user);
        var borrowsCount
            = rentalRepository.countActiveRentalsBy(user);
    
        if(
            bookingsCount + borrowsCount >
            ruleConfiguration.maxBorrowsOrBookings()
        ){
            return false;
        }

        if(borrowsCount == 0) return true;

        List<Rental> allBorrows
            = rentalRepository.findActiveRentalsBy(user);

        var now = Instant.now();

        var lateBorrowsCount = allBorrows.stream()
        
            .filter(rentail -> {
            
                var daysSincePickUp = ChronoUnit.DAYS.between(
                    rentail.getPickUp(),
                    now
                );

                return daysSincePickUp > rentail.getItem().getMaxDays();
            })
            .count();
        
        if(lateBorrowsCount > ruleConfiguration.maxLateBorrows()){
            return false;
        }

        return true;
    }
    
}
