package pollub.labs.ourstuff.ui.components;

import java.util.Locale;
import org.springframework.stereotype.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.data.binder.ValidationException;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemFDO;
import pollub.labs.ourstuff.service.ItemService;
import pollub.labs.ourstuff.service.TranslationProvider;
import pollub.labs.ourstuff.ui.ViewMode;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ItemDialogFactory {

    private final ItemService itemService;
    private final ItemFormFactory itemFormFactory;
    private final NotificationFactory notificationFactory;
    private final TranslationProvider translator;

    public Dialog create(
        ViewMode viewMode,
        Item item,
        Runnable afterSaveItemAction
    ) {

        var itemViewMode = switch(item.getStatus()){
            case AVAILABLE, SUSPENDED, RETIRED -> ViewMode.EDIT;
            case BOOKED, RENTED -> ViewMode.LOCKED;
        };

        var resultantViewMode = switch(viewMode){
            case LOCKED -> ViewMode.LOCKED;
            case EDIT -> itemViewMode == ViewMode.EDIT
                            ? ViewMode.EDIT
                            : ViewMode.LOCKED;
            case NEW -> itemViewMode == ViewMode.EDIT
                            ? ViewMode.NEW
                            : ViewMode.LOCKED;
        };

        Locale uiLocale = UI.getCurrent().getLocale();

        var dialog = new Dialog();

        dialog.setHeaderTitle(switch(resultantViewMode) {
         case LOCKED -> translator.getTranslation(
                           "itemDialog.header.locked", uiLocale);
         case EDIT -> translator.getTranslation(
                           "itemDialog.header.edit", uiLocale);
         case NEW -> translator.getTranslation(
                           "itemDialog.header.new", uiLocale);
        });

        var itemFDO = ItemFDO.builder()
                .ownerName(item.getOwner().getName())
                .since(item.getSince())
                .label(item.getLabel())
                .photo(item.getPhoto())
                .details(item.getDetails())
                .maxDays(item.getMaxDays())
                .status(item.getStatus())
                .build();

        var itemForm = itemFormFactory.create(resultantViewMode);
        itemForm.getLayout().setWidthFull();
        itemForm.getBinder().readBean(itemFDO);
        
        dialog.add(itemForm);

        dialog.getFooter().add(new Button(
            translator.getTranslation("button.cancel", uiLocale),
            click -> dialog.close()
        ));

        if(resultantViewMode == ViewMode.LOCKED) return dialog;

        var saveButton = new Button("Save");
        dialog.getFooter().add(saveButton);

        saveButton.addClickListener(click -> {
            
            try{
                itemForm.getBinder().writeBean(itemFDO);

                var savedItem = itemService.saveItem(item, itemFDO);
                if(savedItem == null) throw new RuntimeException();

                notificationFactory.create(translator.getTranslation(
                    "notification.dataSaved", uiLocale)
                )
                .open();

                dialog.close();
                afterSaveItemAction.run();

            }catch(ValidationException ex){

                notificationFactory.create(
                    translator.getTranslation(
                        "notification.incorrectData",
                        uiLocale
                    )
                )
                .open();

            }catch(RuntimeException ex) {

                notificationFactory.create(
                    translator.getTranslation(
                        "notification.errorDataBase",
                        uiLocale
                    )
                )
                .open();
            }
        });

        return dialog;
    }
}
