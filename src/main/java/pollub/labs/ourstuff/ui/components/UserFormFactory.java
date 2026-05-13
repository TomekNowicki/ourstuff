package pollub.labs.ourstuff.ui.components;

import org.springframework.stereotype.Component;
import pollub.labs.ourstuff.config.PasswordConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.repository.UserRepository;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import pollub.labs.ourstuff.ui.ViewMode;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserFormFactory {

    private final ElementService elementService;
    private final ImageService imageService;
    private final UserRepository userRepository;
    private final UiConfiguration uiConfiguration;
    private final PasswordConfiguration passwordConfiguration;
    private final PasswordFieldFactory passwordCustomFieldFactory;
    private final PhotoUploadFieldFactory photoUploadCustomFieldFactory;


    public UserForm create(ViewMode viewMode) {

        return new UserForm(
            viewMode,
            elementService,
            imageService,
            userRepository,
            uiConfiguration,
            passwordConfiguration,
            passwordCustomFieldFactory,
            photoUploadCustomFieldFactory
        );
    }
}
