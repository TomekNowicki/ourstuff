package pollub.labs.ourstuff.security;

import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AppSecurityService appSecurityService;

    @Override
    public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException {

        User user = userRepository
                    .findByNameIgnoreCase(username)
                    .orElseThrow(() -> new UsernameNotFoundException(""));

        if(user.getRole() == UserRole.OFFBOARDED) {
            throw new UsernameNotFoundException("");
        }

        var userDetails = new org.springframework.security.core.userdetails.User(
            user.getName(),
            user.getPassword(),
            List.of(appSecurityService.userRoleAsAuthority(user.getRole()))
        );

        return userDetails;
    }
}
