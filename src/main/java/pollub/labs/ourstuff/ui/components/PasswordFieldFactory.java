package pollub.labs.ourstuff.ui.components;

import java.util.Locale;
import org.springframework.stereotype.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import pollub.labs.ourstuff.config.PasswordConfiguration;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.TranslationProvider;
import pollub.labs.ourstuff.ui.ViewMode;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PasswordFieldFactory {

    private final PasswordConfiguration passwordConfiguration;
    private final TranslationProvider translator;
    private final ElementService elementService;

    public CustomField<String> create(String label, ViewMode viewMode){

        if(viewMode == ViewMode.LOCKED) throw new IllegalStateException();

        Locale uiLocale = UI.getCurrent().getLocale();
        
        var password = new PasswordField();
        password.setLabel(
            translator.getTranslation("password.label", uiLocale));
        password.setPattern(passwordConfiguration.pattern());
        password.setMinLength(passwordConfiguration.minLength());
        password.setHelperText(
            translator.getTranslation("password.helper", uiLocale));
        password.setErrorMessage(
            translator.getTranslation("password.hint",uiLocale));
        password.setRequired(true);
        password.setEnabled(viewMode == ViewMode.NEW);
        password.setWidthFull();

        var repeat = new PasswordField();
        repeat.setLabel(
            translator.getTranslation("repeat.label", uiLocale));
        repeat.setHelperText(
            translator.getTranslation("repeat.helper", uiLocale));
        repeat.setRequired(true);
        repeat.setErrorMessage(
            translator.getTranslation("repeat.hint", uiLocale));
        repeat.setEnabled(viewMode == ViewMode.NEW);
        repeat.setWidthFull();
    
        password.addValueChangeListener(event -> {
            repeat.setInvalid(
                !password.getValue().equals(repeat.getValue()));
        });
        
        repeat.addValueChangeListener(event -> {
            repeat.setInvalid(
                !password.getValue().equals(repeat.getValue()));
        });

        var editCheckbox = viewMode == ViewMode.EDIT
            ? new Checkbox(translator.getTranslation(
                "password.change", uiLocale), false)
            : null;

        if(editCheckbox != null) {
            editCheckbox.addValueChangeListener(event -> {
                password.setEnabled(editCheckbox.getValue());
                repeat.setEnabled(editCheckbox.getValue());
            });
        }

        var layout = new VerticalLayout(
            editCheckbox != null ? editCheckbox : elementService.noElement(),
            password,
            repeat
        );
        
        layout.getStyle().set(
            "background-color", passwordConfiguration.background());

        return new CustomField<String>() {

            {
                setLabel(label);
                add(layout);
            };
            
            @Override
            protected String generateModelValue() {

                if(
                    editCheckbox != null &&
                    !editCheckbox.getValue()
                ) return User.PASSWORD_EMPTY;

                if(
                    password.isInvalid() ||
                    repeat.isInvalid() || 
                    !password.getValue().equals(repeat.getValue())
                ) return null;

                return password.getValue();
            }

            @Override
            protected void setPresentationValue(String value) {
                //No action here
            }
        };
    }
}