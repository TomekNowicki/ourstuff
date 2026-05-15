package pollub.labs.ourstuff.ui.views;

import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.button.Button;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "logout", layout = MainLayout.class)
@PageTitle("Log out")
@RolesAllowed({UserRole.STANDARD_USER, UserRole.ADMIN_USER})
public class LogoutProcessView extends VerticalLayout {

    public LogoutProcessView(
        AppSecurityService securityService,
        UiConfiguration uiConfiguration
    ){

        var currentUser = securityService.getCurrentUser().orElse(null);

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle()); 

        add(
            new H1(getTranslation("logoutProcess.header")),
            new H2(getTranslation("logoutProcess.question"))
        );

        var buttonPanel = new HorizontalLayout(

            new Button(

                getTranslation("logoutProcess.answerNo"),

                click -> {

                    var backView = switch(currentUser.getRole()) {
                        case ADMIN -> UsersAllView.class;
                        case STANDARD -> UserPulpitView.class;
                        case OFFBOARDED -> HomeView.class;
                    };

                    getUI().ifPresent(ui -> ui.navigate(backView));
                }
            ),

            new Button(
                getTranslation("logoutProcess.answerYes"),
                click -> securityService.logout()
            )

        );

        buttonPanel.setSpacing(true);
        add(buttonPanel);        
    }
}
