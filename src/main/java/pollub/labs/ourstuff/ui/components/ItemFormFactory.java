package pollub.labs.ourstuff.ui.components;

import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.ui.ViewMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ItemFormFactory {

    private final ElementService elementService;
    private final PhotoUploadFieldFactory photoUploadCustomFieldFactory;
    private final RuleConfiguration ruleConfiguration;
    private final UiConfiguration uiConfiguration;

    public ItemForm create(ViewMode viewMode) {

        return new ItemForm(
            viewMode,
            elementService,
            photoUploadCustomFieldFactory,
            ruleConfiguration,
            uiConfiguration
        );
    }
}
