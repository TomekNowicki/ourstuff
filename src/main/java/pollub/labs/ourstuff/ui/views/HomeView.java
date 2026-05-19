package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import lombok.RequiredArgsConstructor;

@Route(value = "/", layout = MainLayout.class)
@PageTitle("OurStuff")
@AnonymousAllowed
@RequiredArgsConstructor
public class HomeView extends VerticalLayout{

    private final UiConfiguration uiConfiguration;
    private final RuleConfiguration rules;

    @PostConstruct
    public void init() {

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());

        add(new H1(getTranslation("homeView.header")));

        add(new H2(getTranslation("homeView.who.header")));
        add(new Paragraph(getTranslation("homeView.who.paragraph")));

        add(new H2(getTranslation("homeView.do")));
        add(new Paragraph(getTranslation("homeView.do.paragraph")));

        add(new H2(getTranslation("homeView.how")));

        add(new UnorderedList(
            new ListItem(getTranslation("homeView.how.rule1", rules.minOfferedItems())),
            new ListItem(getTranslation("homeView.how.rule2", rules.maxBorrowsOrBookings())),
            new ListItem(getTranslation("homeView.how.rule3"))
        ));
    }
}