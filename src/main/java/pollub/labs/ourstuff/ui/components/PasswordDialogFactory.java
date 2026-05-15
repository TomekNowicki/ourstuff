package pollub.labs.ourstuff.ui.components;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.service.TranslationProvider;
import pollub.labs.ourstuff.service.UserService;
import pollub.labs.ourstuff.ui.ViewMode;
import java.util.Locale;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PasswordDialogFactory {

    private final PasswordFieldFactory passwordCustomFieldFactory;
    private final UserService userService;
    private final TranslationProvider translator;

    public Dialog create(User user) {
        
        Locale locale = UI.getCurrent().getLocale();

        var dialog = new Dialog();

        dialog.setHeaderTitle(
            translator.getTranslation(
                "passwordDialog.header", locale, user.getName())
        );

        var field = passwordCustomFieldFactory.create("", ViewMode.EDIT);
        dialog.add(field);

        dialog.getFooter().add(
            new Button(
                translator.getTranslation("button.cancel", locale),
                click -> dialog.close()
            )
        );

        var save = new Button(
            translator.getTranslation("button.save", locale)
        );
        save.addThemeVariants(
            ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR
        );
        dialog.getFooter().add(save);

        save.addClickListener(click -> {
            
            if(field.getValue() == null 
            || field.getValue() == User.PASSWORD_EMPTY) return;

            userService.changePassword(user, field.getValue());
            dialog.close();
        });

        return dialog;
    }
}
