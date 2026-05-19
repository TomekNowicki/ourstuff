package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.router.PageTitle;

import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;
import com.vaadin.flow.component.html.H1;

import pollub.labs.ourstuff.ui.components.ItemDialogFactory;
import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.repository.UserRepository;
import com.vaadin.flow.component.button.Button;
import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.ui.ViewMode;


@Route(value = "/", layout = MainLayout.class)
@PageTitle("OurStuff")
@AnonymousAllowed
@RequiredArgsConstructor
public class HomeView extends VerticalLayout {

    private final ItemDialogFactory factory;
    private final UserRepository repository;
    private final RuleConfiguration ruleConfiguration;

    @PostConstruct
    public void init() {
        add(new H1("HomeView"));

        add(new Button("Test",click -> {
            
            var bob = repository.findByNameIgnoreCase("Bob").get();

            var newItem = Item.builder()
                .owner(bob)
                .label(null)
                .photo(null)
                .details(null)
                .maxDays(ruleConfiguration.defaultDaysLoad())
                .status(ItemStatus.AVAILABLE)
                .build();

            factory.create(
                ViewMode.NEW,
                newItem,
                () -> {}
            ).open();

        }));
    }
}