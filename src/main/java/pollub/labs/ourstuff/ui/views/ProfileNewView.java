package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.UserFDO;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;
import pollub.labs.ourstuff.service.UserService;
import pollub.labs.ourstuff.ui.ViewMode;
import pollub.labs.ourstuff.ui.components.NotificationFactory;
import pollub.labs.ourstuff.ui.components.UserForm;
import pollub.labs.ourstuff.ui.components.UserFormFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import lombok.RequiredArgsConstructor;

@Route(value = "profile/new", layout = MainLayout.class)
@AnonymousAllowed
@PageTitle("Register")
@RequiredArgsConstructor
public class ProfileNewView extends VerticalLayout {

    private final UserRepository userRepository;
    private final UserService userService;
    private final UiConfiguration uiConfiguration;
    private final UserFormFactory userFormFactory;
    private final NotificationFactory notificationFactory;

    private boolean isFirstUser;
    private UserForm userForm;
    private UserFDO newUserFDO;

    @PostConstruct
    public void init() {

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());

        isFirstUser = userRepository.count() == 0;

        add(new H1(
            isFirstUser
                ? getTranslation("profileNew.header.admin")
                : getTranslation("profileNew.header.standard")
            )
        );

        newUserFDO = UserFDO.builder()
            .name(null)
            .email(null)
            .phone(null)
            .password(null)
            .info(getTranslation("user.info.placeholder"))
            .since(null)
            .photo(null)
            .build();

        userForm = userFormFactory.create(ViewMode.NEW);
        userForm.getBinder().readBean(newUserFDO);
        userForm.getLayout().setSizeFull();

        add(userForm);

        var cancelButton = new Button(getTranslation("button.cancel"));
        cancelButton.addClickListener(
            click -> getUI().ifPresent(ui -> ui.navigate(HomeView.class))
        );

        var saveButton = new Button(getTranslation("button.save"));
        saveButton.addClickListener(click -> handleClick(click));

        var buttonPanel = new HorizontalLayout(cancelButton, saveButton);
        buttonPanel.setWidthFull();
        buttonPanel.setJustifyContentMode(JustifyContentMode.CENTER);
        buttonPanel.setSpacing(true);
        
        add(buttonPanel);    
    }

    private void handleClick(ClickEvent<Button> e) {

        try{

            userForm.getBinder().writeBean(newUserFDO);

            var savedUser = userService.addNewUser(
                newUserFDO,
                isFirstUser ? UserRole.ADMIN : UserRole.STANDARD
            );

            if(savedUser == null) throw new RuntimeException();

            notificationFactory
                .create(getTranslation("notification.dataSaved"))
                .open();

            getUI().ifPresent(ui -> ui.navigate(LoginProcessView.class));

        } catch(ValidationException ex) {
            notificationFactory
                .create(getTranslation("notification.incorrectData"))
                .open();
        } catch(RuntimeException ex) {
            notificationFactory
                .create(getTranslation("notification.errorDataBase"))
                .open();
        }
    }
}