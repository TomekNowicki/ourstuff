package pollub.labs.ourstuff.ui.components;

import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemFDO;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.ui.ViewMode;
import java.util.stream.IntStream;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;
import lombok.Getter;

@Getter
class ItemForm extends Composite<FormLayout> {

    private final Binder<ItemFDO> binder = new Binder<>(ItemFDO.class);
    
    public ItemForm(
        ViewMode viewMode,
        ElementService elementService,
        PhotoUploadFieldFactory photoUploadCustomFieldFactory,
        RuleConfiguration ruleConfiguration,
        UiConfiguration uiConfiguration
    ) {

        var itemLabelField= new TextField(getTranslation("item.label.label"));
        itemLabelField.setWidthFull();
        itemLabelField.setReadOnly(viewMode == ViewMode.LOCKED);
        
        binder.forField(itemLabelField)
            .asRequired(getTranslation("itemForm.labelRequired"))
            .withValidator(new StringLengthValidator(
                getTranslation(
                    "itemForm.labelHint",
                    Item.LABEL_MIN_LENGTH,
                    Item.LABEL_MAX_LENGTH
                ),
                Item.LABEL_MIN_LENGTH,
                Item.LABEL_MAX_LENGTH
            ))
            .bind(ItemFDO::getLabel, ItemFDO::setLabel);

        var ownerNameField= new TextField(getTranslation("item.label.owner"));
        ownerNameField.setWidthFull();
        ownerNameField.setReadOnly(true);

        binder.bind(
            ownerNameField, ItemFDO::getOwnerName, ItemFDO::setOwnerName);

        var sinceField = new DatePicker(getTranslation("item.label.since"));
        sinceField.setWidthFull();
        sinceField.setReadOnly(true);
        
        binder.forField(sinceField)
         .withConverter(
           localDate -> localDate == null 
                         ? null 
                         : elementService.localDateToInstant(localDate),
           instant -> instant == null
                         ? null
                         : elementService.instantToLocalDate(instant)
        )
        .bind(ItemFDO::getSince, ItemFDO::setSince);

        var itemStatusField 
            = new ComboBox<ItemStatus>(getTranslation("item.label.status"));
        itemStatusField.setItems(ItemStatus.values());
        itemStatusField.setWidthFull();
        itemLabelField.setReadOnly(viewMode == ViewMode.LOCKED);

        binder.forField(itemStatusField)
            .asRequired()
            .withValidator(
                status -> status != null && status.isStatusUserCanSet(),
                getTranslation("itemForm.statusHint")
            )
            .bind(ItemFDO::getStatus, ItemFDO::setStatus);

        var itemDetailsField 
            = new TextArea(getTranslation("item.label.details"));
        itemDetailsField.setMinRows(uiConfiguration.infoMinRows());
        itemDetailsField.setMaxRows(uiConfiguration.infoMaxRows());
        itemDetailsField.setWidthFull();
        itemDetailsField.setReadOnly(viewMode == ViewMode.LOCKED);

        binder.forField(itemDetailsField)
            .asRequired(getTranslation("itemForm.detailsRequired"))
            .withValidator(new StringLengthValidator(
                getTranslation(
                    "itemForm.detailsHint",
                    Item.DETAILS_MIN_LENGTH,
                    Item.DETAILS_MAX_LENGHT
                ),
                Item.DETAILS_MIN_LENGTH,
                Item.DETAILS_MAX_LENGHT
            ))
            .bind(ItemFDO::getDetails, ItemFDO::setDetails);

        var itemMaxDaysField
            = new ComboBox<Byte>(getTranslation("item.label.maxDays"));
        itemMaxDaysField.setWidthFull();
        itemMaxDaysField.setReadOnly(viewMode == ViewMode.LOCKED);

        itemMaxDaysField.setItems(
            IntStream.rangeClosed(
                ruleConfiguration.minDaysLoan(),
                ruleConfiguration.maxDaysLoan()
            ).mapToObj(i -> (byte) i).toList()
        );

        binder.forField(itemMaxDaysField)
            .asRequired()
            .bind(ItemFDO::getMaxDays, ItemFDO::setMaxDays);

        var photoField = photoUploadCustomFieldFactory.create(
            getTranslation("item.label.photo"),
            viewMode,
            getTranslation("itemForm.photoAlt")
        );

        photoField.setWidthFull();

        binder.forField(photoField)
            .asRequired(getTranslation("itemForm.photoRequired"))
            .bind(ItemFDO::getPhoto, ItemFDO::setPhoto);

        getContent().add(
            new VerticalLayout(
                itemLabelField,
                ownerNameField,
                sinceField,
                itemStatusField
            ),
            new VerticalLayout(itemDetailsField, itemMaxDaysField),
            new VerticalLayout(photoField)
        );
    }

    public FormLayout getLayout() {
        return getContent();
    }
}