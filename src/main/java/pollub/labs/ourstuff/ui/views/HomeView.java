package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.component.html.H1;

import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.ui.ViewMode;
import pollub.labs.ourstuff.ui.components.PhotoUploadFieldFactory;

@Route(value = "/", layout = MainLayout.class)
@PageTitle("OurStuff")
@RequiredArgsConstructor
public class HomeView extends VerticalLayout {

    private final PhotoUploadFieldFactory factory;

    @PostConstruct
    public void init() {
        add(new H1("HomeView"));

        add(factory.create("Nowe zdjęcie", ViewMode.NEW, ""));
    }
}