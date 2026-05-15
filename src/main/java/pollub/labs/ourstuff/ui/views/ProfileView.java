package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserFDO;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.service.UserService;
import pollub.labs.ourstuff.ui.ViewMode;
import pollub.labs.ourstuff.ui.components.NotificationFactory;
import pollub.labs.ourstuff.ui.components.UserForm;
import pollub.labs.ourstuff.ui.components.UserFormFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Route(value = "profile/mine", layout = MainLayout.class)
@PageTitle("My Profile")
@RolesAllowed({UserRole.STANDARD_USER, UserRole.ADMIN_USER})
@RequiredArgsConstructor
public class ProfileView extends VerticalLayout implements AfterNavigationObserver {

    private final UiConfiguration uiConfiguration;
    private final UserFormFactory userFormFactory;
    private final AppSecurityService securityService;
    private final UserService userService;
    private final NotificationFactory notificationFactory;

    private User currentUser = null;
    private UserForm userForm = null;
    private UserFDO currentUserFDO = null;
    private H1 viewHeader = new H1();

    @PostConstruct
    public void init() {

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());

        add(viewHeader);
        add(new H2(getTranslation("profile.subHeader")));

        userForm = userFormFactory.create(ViewMode.EDIT);
        userForm.getLayout().setSizeFull();
        add(userForm);

        var cancelButton = new Button(getTranslation("button.cancel"));
        var saveButton = new Button(getTranslation("button.save"));

        var buttonPanel = new HorizontalLayout(cancelButton, saveButton);
        buttonPanel.setWidthFull();
        buttonPanel.setJustifyContentMode(JustifyContentMode.CENTER);
        buttonPanel.setSpacing(true);
        
        add(buttonPanel);

        cancelButton.addClickListener(click -> {
            getUI().ifPresent(ui -> ui.navigate(LoginSuccessfulView.class));
        });

        saveButton.addClickListener(click -> {

            try {

                userForm.getBinder().writeBean(currentUserFDO);

                var savedUser = userService.updateUser(
                    currentUser,
                    currentUserFDO
                );
                
                if(savedUser == null) throw new RuntimeException();

                notificationFactory
                    .create(getTranslation("notification.dataSaved"))
                    .open();

            } catch(ValidationException ex) {
                notificationFactory
                    .create(getTranslation("notification.incorrectData"))
                    .open();
            } catch(RuntimeException ex) {
                notificationFactory
                    .create(getTranslation("notification.errorDataBase"))
                    .open();
            }
        });
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {

        currentUser = securityService.getCurrentUser().orElseThrow();

        viewHeader.setText(
            getTranslation("profile.header", currentUser.getName())
        );

        currentUserFDO = UserFDO.builder()
            .name(currentUser.getName())
            .since(currentUser.getSince())
            .email(currentUser.getEmail())
            .phone(currentUser.getPhone())
            .password(User.PASSWORD_EMPTY)
            .info(currentUser.getInfo())
            .photo(currentUser.getPhoto())
            .build();

        userForm.getBinder().readBean(currentUserFDO);
    }
}