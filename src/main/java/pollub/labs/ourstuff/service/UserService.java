package pollub.labs.ourstuff.service;

import lombok.RequiredArgsConstructor;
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
}
