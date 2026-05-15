package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.UserRepository;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.ui.components.AvatarFactory;
import pollub.labs.ourstuff.ui.components.PasswordDialogFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Route(value = "users/all", layout = MainLayout.class)
@PageTitle("Users")
@RolesAllowed({UserRole.ADMIN_USER})
@RequiredArgsConstructor
public class UsersAllView extends VerticalLayout {

    private final ElementService fieldService;
    private final UserRepository userRepository;
    private final AvatarFactory avatarFactory;
    private final UiConfiguration uiConfiguration;
    private final PasswordDialogFactory changePasswordDialogFactory;

    @PostConstruct
    public void init() {

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());   

        add(new H1(getTranslation("usersAll.header") ));
        add(new Paragraph(getTranslation("usersAll.subHeader")));

        var userGrid = new Grid<User>();

        userGrid.setSelectionMode(Grid.SelectionMode.SINGLE);

        userGrid.addComponentColumn(user -> avatarFactory.create(user, true))
            .setHeader(getTranslation("user.label.photo"));

        userGrid.addColumn(User::getName)
            .setHeader(getTranslation("user.label.name"));

        userGrid.addColumn(
            user -> fieldService.instantToLocalDate(user.getSince())
            )
            .setHeader(getTranslation("user.label.since"));

        userGrid.addColumn(User::getRole)
            .setHeader(getTranslation("user.label.status"));

        userGrid.addComponentColumn(user -> {

            var icon = VaadinIcon.PASSWORD.create();
            icon.addClickListener(
                click -> changePasswordDialogFactory.create(user).open()
            );
            
            return icon;

        }).setHeader(getTranslation("password.label"));
        
        userGrid.getColumns().forEach(
            column -> column.setTextAlign(ColumnTextAlign.CENTER)
        );

        userGrid.setItemsPageable(
            pageable -> userRepository
                         .findAllByRoleNot(UserRole.ADMIN, pageable)
                         .getContent()
        );

        add(userGrid);
    }
}
