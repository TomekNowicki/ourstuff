package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;

import com.vaadin.flow.component.html.H1;

@Route(value = "stuff/others", layout = MainLayout.class)
@PageTitle("Other's stuff")
@RolesAllowed({UserRole.STANDARD_USER})
public class ItemsOthersView extends VerticalLayout{

    @PostConstruct
    public void init() {
        add(new H1("ItemsOthersView"));
    }
}
