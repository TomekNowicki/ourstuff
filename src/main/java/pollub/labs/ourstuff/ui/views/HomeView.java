package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.router.PageTitle;

import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.component.html.H1;

import pollub.labs.ourstuff.ui.components.PasswordDialogFactory;
import pollub.labs.ourstuff.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import com.vaadin.flow.component.button.Button;

@Route(value = "/", layout = MainLayout.class)
@PageTitle("OurStuff")
@AnonymousAllowed
@RequiredArgsConstructor
public class HomeView extends VerticalLayout {

    private final PasswordDialogFactory factory;
    private final UserRepository repository;

    @PostConstruct
    public void init() {
        add(new H1("HomeView"));

        var bob = repository.findByNameIgnoreCase("Bob").get();
        
        add(new Button(
            "Test",
            click -> factory.create(bob).open()
        ));
    }
}