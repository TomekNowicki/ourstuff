package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.html.H1;

@Route(value = "logout", layout = MainLayout.class)
@PageTitle("Log out")
@RolesAllowed({UserRole.STANDARD_USER, UserRole.ADMIN_USER})
public class LogoutProcessView extends VerticalLayout {

    public LogoutProcessView() {
        add(new H1("LogoutProcessView"));
    }
}
