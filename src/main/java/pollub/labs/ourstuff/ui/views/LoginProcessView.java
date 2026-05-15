package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import pollub.labs.ourstuff.ui.components.NotificationFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;

@Route(value = "login", layout = MainLayout.class)
@PageTitle("Log in")
@AnonymousAllowed
public class LoginProcessView extends VerticalLayout
    implements BeforeEnterObserver {

    private LoginForm login = new LoginForm();

    public LoginProcessView(
        NotificationFactory notificationFactory
    ) {
        
        addClassName("login-view");
        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);

        add(
            new H1(getTranslation("appName")),
            login
        );

        login.setAction("login");

        login.addForgotPasswordListener(event -> {

            notificationFactory
                .create(getTranslation("loginProcess.forgetInfo"))
                .open();
        });
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        
        if(beforeEnterEvent
            .getLocation()
            .getQueryParameters()
            .getParameters()
            .containsKey("error")) {
                login.setError(true);
        }
    }
}
