package pollub.labs.ourstuff.ui.components;

import org.springframework.stereotype.Component;
import com.vaadin.flow.component.customfield.CustomField;
import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import pollub.labs.ourstuff.ui.ViewMode;

@Component
@RequiredArgsConstructor
public class PhotoUploadFieldFactory {

    private final ElementService fieldService;
    private final ImageService imageService;
    private final UiConfiguration uiConfiguration;

    public CustomField<byte[]> create(
        String label,
        ViewMode viewMode,
        String previewImageAlt
    ){

        return new PhotoUploadField(
            label,
            viewMode,
            previewImageAlt,
            imageService,
            fieldService,
            uiConfiguration
        );    
    }
}
