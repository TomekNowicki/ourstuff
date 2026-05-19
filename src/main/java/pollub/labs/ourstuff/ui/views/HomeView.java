package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.router.PageTitle;


import pollub.labs.ourstuff.ui.layouts.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.annotation.PostConstruct;



import com.vaadin.flow.component.html.H1;

import pollub.labs.ourstuff.repository.UserRepository;
import pollub.labs.ourstuff.repository.ItemRepository;
import pollub.labs.ourstuff.ui.components.ItemCardFactory;
import org.springframework.data.domain.PageRequest;
import lombok.RequiredArgsConstructor;



@Route(value = "", layout = MainLayout.class)
@PageTitle("OurStuff")
@AnonymousAllowed
@RequiredArgsConstructor
public class HomeView extends VerticalLayout {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ItemCardFactory factory;
    
    @PostConstruct
    public void init() {
        add(new H1("HomeView"));

        var kelly = userRepository.findByNameIgnoreCase("Kelly").get();

        var page = itemRepository.findAllByOwnerNot(
            kelly,
            PageRequest.of(0, 1)
        );
        
        var item = page.getContent().stream().findFirst().orElseThrow();

        add(factory.create(item, kelly));
    }
}