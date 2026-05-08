package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.component.html.H1;

import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.service.TranslationProvider;
import com.vaadin.flow.component.html.Paragraph;
import java.util.Locale;

@Route(value = "/", layout = MainLayout.class)
@PageTitle("OurStuff")
@RequiredArgsConstructor
public class HomeView extends VerticalLayout {

    private final TranslationProvider translator;

    @PostConstruct
    public void init() {
        add(new H1("HomeView"));

        add(new Paragraph(translator.getTranslation(
            "homeView.who.paragraph",
            Locale.ENGLISH
        )));

        add(new Paragraph(translator.getTranslation(
            "homeView.who.paragraph",
            Locale.forLanguageTag("pl-PL"
        ))));

        add(new Paragraph(translator.getTranslation(
            "homeView.who.paragraph",
            Locale.forLanguageTag("uk-UA"
        ))));
    }
}