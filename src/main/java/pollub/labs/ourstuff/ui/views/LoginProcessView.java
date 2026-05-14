package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.router.PageTitle;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.component.html.H1;

@Route(value = "login", layout = MainLayout.class)
@PageTitle("Log in")
@AnonymousAllowed
public class LoginProcessView extends VerticalLayout {

    @PostConstruct
    public void init() {
        add(new H1("LoginProcessView"));
    }
}
