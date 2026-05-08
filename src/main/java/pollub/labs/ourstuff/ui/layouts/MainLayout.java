package pollub.labs.ourstuff.ui.layouts;

import com.vaadin.flow.router.Layout;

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
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {
        anonymousMenu();
        adminMenu();
        standardUserMenu();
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