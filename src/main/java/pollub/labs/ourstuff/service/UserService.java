package pollub.labs.ourstuff.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserFDO;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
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
}
