package pollub.labs.ourstuff.service;

import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.stereotype.Component;
import com.vaadin.flow.i18n.I18NProvider;

@Component
public class TranslationProvider implements I18NProvider {

    private final MessageSource messageSource;

    public TranslationProvider(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public List<Locale> getProvidedLocales() {

        return List.of(
            Locale.ENGLISH,
            Locale.forLanguageTag("pl-PL"),
            Locale.forLanguageTag("uk-UA")
        );
    }

    @Override
    public String getTranslation(
        String key, Locale locale, Object... params) {

        try {
            return messageSource.getMessage(key, params, locale);
        } catch (NoSuchMessageException e) {
            return "!" + key;
        }
    }

    public String getFlag(Locale locale) {

        return switch (locale.getLanguage()) {
            case "en" -> "🇬🇧";
            case "pl" -> "🇵🇱";
            case "uk" -> "🇺🇦";
            default -> "🇬🇧";
        };
    }
}
