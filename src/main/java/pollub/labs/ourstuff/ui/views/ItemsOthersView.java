package pollub.labs.ourstuff.ui.views;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.virtuallist.VirtualList;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.ItemRepository;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.ui.components.ItemCardFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "stuff/others", layout = MainLayout.class)
@PageTitle("Other's stuff")
@RolesAllowed({UserRole.STANDARD_USER})
@RequiredArgsConstructor
public class ItemsOthersView extends VerticalLayout {

    private final AppSecurityService securityService;
    private final ItemRepository itemRepository;
    private final UiConfiguration uiConfiguration;
    private final ItemCardFactory itemCardFactory;

    private User currentUser;

    @PostConstruct
    public void init() {

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());

        currentUser = securityService.getCurrentUser().orElseThrow();

        add(new H1(getTranslation("itemsOthers.header")));

        VirtualList<Item> itemVirtualList = new VirtualList<>();
        itemVirtualList.setSizeFull();

        itemVirtualList.setDataProvider(DataProvider.fromCallbacks(
            
            query -> {
                int page = query.getOffset() / query.getLimit();
                
                Pageable pageable = PageRequest.of(
                    page,
                    query.getLimit(),
                    Sort.by(Item.SINCE_AS_SORT_PROPERTY)
                );
                
                return itemRepository
                        .findAllByOwnerNot(currentUser, pageable)
                        .getContent()
                        .stream();
            },
            
            query -> {
                return (int) itemRepository.countByOwnerNot(currentUser);
            }
        ));

        itemVirtualList.setRenderer(new ItemCardRenderer());

        add(itemVirtualList);        
        expand(itemVirtualList);
    }

    public class ItemCardRenderer extends ComponentRenderer<Div, Item> {

        public ItemCardRenderer() {
            super(item -> new Div());
        }

        @Override
        public Div createComponent(Item item) {

            var div = new Div(itemCardFactory.create(item, currentUser));
                
            div.getStyle().set("display", "flex");
            div.getStyle().set("justify-content", "center");
            div.getStyle().set("width", "100%");
            div.getStyle().set("margin-bottom", "16px");

            return div;
        }
    }
}
