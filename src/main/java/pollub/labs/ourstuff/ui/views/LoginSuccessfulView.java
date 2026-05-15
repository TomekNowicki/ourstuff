package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.security.AppSecurityService;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Route("login/successful")
@PageTitle("Log in")
@RolesAllowed({UserRole.STANDARD_USER, UserRole.ADMIN_USER})
@RequiredArgsConstructor
public class LoginSuccessfulView extends VerticalLayout
                                implements BeforeEnterObserver{

    private final AppSecurityService appSecurityService;

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        var currentUser = appSecurityService.getCurrentUser().orElseThrow();

        switch (currentUser.getRole()) {
            case ADMIN -> event.forwardTo(UsersAllView.class);
            case STANDARD -> event.forwardTo(UserPulpitView.class);
            case OFFBOARDED -> event.forwardTo(HomeView.class);
        }
    }
}