package pollub.labs.ourstuff.security;

import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppSecurityService {

    private final UserRepository userRepository;

    public GrantedAuthority userRoleAsAuthority(UserRole userRole) {

        return new SimpleGrantedAuthority("ROLE_" + userRole.toString());
    }

    public Optional<User> getCurrentUser() {

        Authentication auth
            = SecurityContextHolder.getContext().getAuthentication();

        if(auth == null || !(auth.getPrincipal() instanceof UserDetails)) {
            return Optional.empty();
        }

        return userRepository.findByNameIgnoreCase(auth.getName());
    }

    public void logout() {

        UI.getCurrent().getPage().setLocation("/");
        VaadinSession.getCurrent().getSession().invalidate();
        
        SecurityContextLogoutHandler logoutHandler
            = new SecurityContextLogoutHandler();

        logoutHandler.logout(
            VaadinServletRequest.getCurrent(),
            VaadinServletResponse.getCurrent(),
            SecurityContextHolder.getContext().getAuthentication()
        );
    }
}
