package pollub.labs.ourstuff.ui.components;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;
import pollub.labs.ourstuff.config.PasswordConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserFDO;
import pollub.labs.ourstuff.repository.UserRepository;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import pollub.labs.ourstuff.ui.ViewMode;
import lombok.Getter;

@Getter
public class UserForm extends Composite<FormLayout> {

    private final Binder<UserFDO> binder;

    public UserForm(
        ViewMode viewMode,
        ElementService elementService,
        ImageService imageService,
        UserRepository userRepository,
        UiConfiguration uiConfiguration,
        PasswordConfiguration passwordConfiguration,
        PasswordFieldFactory passwordCustomFieldFactory,
        PhotoUploadFieldFactory photoUploadCustomFieldFactory
    ){

        binder = new Binder<UserFDO>(UserFDO.class);

        var userNameField = new TextField(getTranslation("user.label.name"));
        userNameField.setWidthFull();
        userNameField.setReadOnly(
            viewMode == ViewMode.EDIT || viewMode == ViewMode.LOCKED
        );

        if(viewMode == ViewMode.NEW) {

            binder.forField(userNameField)
                .asRequired(getTranslation("userForm.nameRequired"))
                .withValidator(new StringLengthValidator(
                    getTranslation(
                        "userForm.nameHint1",
                        User.NAME_MIN_LENGTH,
                        User.NAME_MAX_LENGTH
                    ),
                    User.NAME_MIN_LENGTH,
                    User.NAME_MAX_LENGTH
                ))
                .withValidator(
                    name -> !userRepository.existsByNameIgnoreCase(name),
                    getTranslation("userForm.nameHint2"
                ))
                .bind(UserFDO::getName, UserFDO::setName);

        } else {

            binder.bind(userNameField, UserFDO::getName, UserFDO::setName);
        }

        DatePicker sinceField = null;

        if(viewMode != ViewMode.NEW) {

            sinceField = new DatePicker(getTranslation("user.label.since"));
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
                .bind(UserFDO::getSince, UserFDO::setSince);
        }

        var emailField = new EmailField(getTranslation("user.label.email"));
        emailField.setWidthFull();
        emailField.setReadOnly(viewMode == ViewMode.LOCKED);

        binder.forField(emailField)
         .asRequired(getTranslation("userForm.emailRequired"))
         .withValidator(
           email -> 
            switch (viewMode) {
             case NEW -> !userRepository.existsByEmailIgnoreCase(email);
             case EDIT, LOCKED ->
                !userRepository.existsByEmailIgnoreCaseAndNameNot(
                                     email, userNameField.getValue());
           },
         getTranslation("userForm.emailHint")
        )
        .bind(UserFDO::getEmail, UserFDO::setEmail);        

        var phoneFiled = new TextField(getTranslation("user.label.phone"));
        phoneFiled.setWidthFull();
        phoneFiled.setReadOnly(viewMode == ViewMode.LOCKED);
        
        phoneFiled.addBlurListener(event -> {
            var rawNumber = phoneFiled.getValue();
            if(!elementService.isPhoneNumberCorrect(rawNumber)) return;
            phoneFiled.setValue(elementService.formatPhoneNumber(rawNumber));
        });

        binder.forField(phoneFiled)
         .asRequired(getTranslation("userForm.phoneRequired"))
         .withValidator(
           phone -> elementService.isPhoneNumberCorrect(phone),
           getTranslation("userForm.phoneHint1")
         )
         .withValidator(
           phone ->
            switch (viewMode) {
             case NEW -> !userRepository.existsByPhone(phone);
             case EDIT, LOCKED -> !userRepository.existsByPhoneAndNameNot(
                                            phone, userNameField.getValue());
            },
            getTranslation("userForm.phoneHint2")
         )            
         .bind(UserFDO::getPhone, UserFDO::setPhone);

        var passwordCustomField = switch(viewMode) {
         case NEW -> passwordCustomFieldFactory.create(
                        getTranslation("userForm.passwordNew"), viewMode);
         case EDIT -> passwordCustomFieldFactory.create(
                        getTranslation("userForm.passwordEdit"), viewMode);
         case LOCKED -> null;
        };
        
        if(passwordCustomField != null) {

            binder.forField(passwordCustomField)
                .asRequired(getTranslation("userForm.passwordRequired"))
                .bind(UserFDO::getPassword, UserFDO::setPassword);
        }
        
        var userInfoField = new TextArea(getTranslation("user.label.info"));
        userInfoField.setWidthFull();
        userInfoField.setReadOnly(viewMode == ViewMode.LOCKED);
        userInfoField.setMinRows(uiConfiguration.infoMinRows());
        userInfoField.setMaxRows(uiConfiguration.infoMaxRows());

        binder.forField(userInfoField)
            .asRequired(getTranslation("userForm.infoRequired"))
            .bind(UserFDO::getInfo, UserFDO::setInfo);

        var photoFiled = photoUploadCustomFieldFactory.create(
            getTranslation("user.label.photo"),
            viewMode,
            getTranslation("userForm.photoAlt")
        );

        photoFiled.setWidthFull();

        binder.forField(photoFiled)
            .asRequired(getTranslation("user.alt.photo"))
            .bind(UserFDO::getPhoto, UserFDO::setPhoto);

        getContent().add(

            new VerticalLayout(
                userNameField,
                sinceField != null ? sinceField: elementService.noElement(),
                phoneFiled,
                emailField
            ),

            passwordCustomField != null 
                ? passwordCustomField
                : elementService.noElement(),

            new VerticalLayout(userInfoField),

            new VerticalLayout(photoFiled)
        );
    }

    public FormLayout getLayout() {

        return getContent();
    }
}