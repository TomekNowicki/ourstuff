package pollub.labs.ourstuff.ui.layouts;

import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import pollub.labs.ourstuff.service.TranslationProvider;
import pollub.labs.ourstuff.ui.views.HomeView;
import pollub.labs.ourstuff.ui.views.ItemsMineView;
import pollub.labs.ourstuff.ui.views.ItemsOthersView;
import pollub.labs.ourstuff.ui.views.LoginProcessView;
import pollub.labs.ourstuff.ui.views.LogoutProcessView;
import pollub.labs.ourstuff.ui.views.ProfileNewView;
import pollub.labs.ourstuff.ui.views.ProfileView;
import pollub.labs.ourstuff.ui.views.UserPulpitView;
import pollub.labs.ourstuff.ui.views.UsersAllView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.UI;
import java.util.Locale;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.ui.components.AvatarFactory;

@Layout
@AnonymousAllowed
public class MainLayout extends AppLayout {

    private User currentUser;

    public MainLayout(
        TranslationProvider translator,
        UiConfiguration uiConfiguration,
        AppSecurityService securityService,
        AvatarFactory avatarFactory
    ) {

        currentUser = securityService.getCurrentUser().orElse(null);

        ComboBox<Locale> languageBox = new ComboBox<>();
        languageBox.setWidth("70px");
        languageBox.setItems(translator.getProvidedLocales());
        languageBox.setItemLabelGenerator(locale -> translator.getFlag(locale));
        languageBox.setValue(UI.getCurrent().getLocale());
        languageBox.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                VaadinSession.getCurrent().setLocale(event.getValue());
                UI.getCurrent().getPage().reload();
            }
        });

        var toolsPanel = new VerticalLayout(
            languageBox,
            new DrawerToggle()
        );
        toolsPanel.setWidth(null);
        toolsPanel.setAlignItems(Alignment.START);

        var titlePanel = new VerticalLayout(
            new H1(getTranslation("appName")),
            new H2(getTranslation("slogan"))
        );

        titlePanel.setWidthFull();
        titlePanel.setAlignItems(Alignment.CENTER);

        var userPanel = new VerticalLayout();

        userPanel.setWidth(null);
        userPanel.setAlignItems(Alignment.END);

        if(currentUser != null) {
        var logoutIcon = VaadinIcon.SIGN_OUT.create();
    
        logoutIcon.addClickListener(
            click -> UI.getCurrent().navigate(LogoutProcessView.class)
        );

        userPanel.add(
            avatarFactory.create(currentUser, false),
            logoutIcon
        );
}

        var header = new HorizontalLayout(toolsPanel, titlePanel, userPanel);

        header.setWidthFull();
        header.setFlexGrow(1, titlePanel);
        header.getStyle().set("background-image", "url('" + uiConfiguration.banner() + "')");
        header.getStyle().set("background-size", "cover");
        header.getStyle().set("background-position", "center");
        header.getStyle().set("background-repeat", "no-repeat");

        addToNavbar(header);
        
        if(currentUser == null) {
            anonymousMenu();
        }
        
        if(currentUser != null && currentUser.getRole() == UserRole.ADMIN) {
            adminMenu();
        }

        if(currentUser != null && currentUser.getRole() == UserRole.STANDARD ) {
            standardUserMenu();
        }
    }

    private void anonymousMenu() {

        var anonymousNav = new SideNav();

        anonymousNav.addItem(

            new SideNavItem(
                getTranslation("menu.home"),
                HomeView.class,
                VaadinIcon.HOME.create()
            ),

            new SideNavItem(
                getTranslation("menu.login"),
                LoginProcessView.class,
                VaadinIcon.SIGN_IN.create()
            ),
                
            new SideNavItem(
                getTranslation("menu.register"),
                ProfileNewView.class,
                VaadinIcon.USER.create()
            )
        );

        addToDrawer(anonymousNav); 
    }

    private void adminMenu() {

        var adminSideNav = new SideNav();

        adminSideNav.addItem(

            new SideNavItem(
                getTranslation("menu.users"),
                UsersAllView.class,
                VaadinIcon.USERS.create()
            ),

            new SideNavItem(
                getTranslation("menu.myProfil"),
                ProfileView.class,
                VaadinIcon.USER.create()
            ),

            new SideNavItem(
                getTranslation("menu.logout"),
                LogoutProcessView.class,
                VaadinIcon.SIGN_OUT.create()
            )
        );

        addToDrawer(adminSideNav);
    }

    private void standardUserMenu() {

        var userSideNav = new SideNav();

        userSideNav.addItem(

            new SideNavItem(
                getTranslation("menu.myPulpit"),
                UserPulpitView.class,
                VaadinIcon.DESKTOP.create()
            ),

            new SideNavItem(
                getTranslation("menu.myStuff"),
                ItemsMineView.class,
                VaadinIcon.CUBES.create()
            ),

            new SideNavItem(
                getTranslation("menu.otherStuff"),
                ItemsOthersView.class,
                VaadinIcon.SEARCH.create()
            ),

            new SideNavItem(
                getTranslation("menu.myProfil"),
                ProfileView.class,
                VaadinIcon.USER.create()
            ),

            new SideNavItem(
                getTranslation("menu.logout"),
                LogoutProcessView.class,
                VaadinIcon.SIGN_OUT.create()
            )
        );

        addToDrawer(userSideNav);
    }
}