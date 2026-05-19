package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.repository.ItemRepository;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.ui.ViewMode;
import pollub.labs.ourstuff.ui.components.AvatarFactory;
import pollub.labs.ourstuff.ui.components.ItemDialogFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Route(value = "stuff/mine", layout = MainLayout.class)
@PageTitle("My stuff")
@RolesAllowed({UserRole.STANDARD_USER})
@RequiredArgsConstructor
public class ItemsMineView extends VerticalLayout {

    private final AppSecurityService securityService;
    private final ElementService fieldService;
    private final ItemRepository itemRepository;
    private final AvatarFactory avatarFactory;
    private final UiConfiguration uiConfiguration;
    private final RuleConfiguration ruleConfiguration;
    private final ItemDialogFactory itemDialogFactory;

    private final Grid<Item> itemGrid = new Grid<>();

    @PostConstruct
    public void init() {

        var currentUser = securityService.getCurrentUser()
                            .orElseThrow();

        setWidthFull();
        setMaxWidth(uiConfiguration.maxWidth());
        getStyle().setMargin(uiConfiguration.marginStyle());

        add(new H1(getTranslation("itemsMine.header")));

        var statusComboBox = new MultiSelectComboBox<ItemStatus>(
            getTranslation("itemsMine.filterLabel"));
        
        statusComboBox.setItems(ItemStatus.values());
        statusComboBox.setValue(ItemStatus.getDefaultFilterValues());
        
        statusComboBox.addValueChangeListener(event -> {

            if(event.getValue().isEmpty()) {
                statusComboBox.setValue(event.getOldValue());
            }

            itemGrid.getDataProvider().refreshAll();
        });    

        var newItemButton = new Button(
            getTranslation("itemsMine.buttonNewLable"),
            new Icon(VaadinIcon.PLUS)
        );

        newItemButton.addClickListener(click ->  {

            var newItem = Item.builder()
                .owner(currentUser)
                .label(null)
                .photo(null)
                .details(null)
                .maxDays(ruleConfiguration.defaultDaysLoad())
                .status(ItemStatus.AVAILABLE)
                .build();

            itemDialogFactory.create(
                ViewMode.NEW,
                newItem,
                () -> itemGrid.getDataProvider().refreshAll()
            ).open();

        });

        var topPanel = new HorizontalLayout(
            statusComboBox,
            newItemButton
        );
        
        topPanel.setWidthFull();
        topPanel.setAlignItems(FlexComponent.Alignment.END);
        topPanel.setJustifyContentMode(JustifyContentMode.BETWEEN);

        add(topPanel);

        itemGrid.setSelectionMode(Grid.SelectionMode.SINGLE);

        itemGrid.addComponentColumn(
                item -> avatarFactory.create(item,false)
            )
            .setHeader(getTranslation("item.label.photo"));

        itemGrid.addColumn(Item::getLabel)
            .setHeader(getTranslation("item.label.label"));

        itemGrid.addColumn(
                item -> fieldService.instantToLocalDate(
                    item.getSince())
            )
            .setHeader(getTranslation("item.label.since"))
            .setSortProperty(Item.SINCE_AS_SORT_PROPERTY);

        itemGrid.addColumn(Item::getStatus)
            .setHeader(getTranslation("item.label.status"))
            .setSortProperty(Item.STATUS_AS_SORT_PROPERTY);

        itemGrid.getColumns().forEach(
            column -> column.setTextAlign(ColumnTextAlign.CENTER)
        );

        itemGrid.setItemsPageable(

            pageable -> itemRepository.findAllByOwnerAndStatusIn(
                            currentUser,
                            statusComboBox.getValue(),
                            pageable
                        ).getContent()
        );

        itemGrid.addSelectionListener(event -> {
            
            var selectedItem
                = event.getFirstSelectedItem().orElse(null);

            if(selectedItem == null) return;
            selectedItem.setOwner(currentUser);

            itemDialogFactory.create(
                ViewMode.EDIT, 
                selectedItem,
                () -> itemGrid.getDataProvider().refreshAll()
            ).open();
        
        });

        add(itemGrid);
    }

}
