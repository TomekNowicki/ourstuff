package pollub.labs.ourstuff.ui.components;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import pollub.labs.ourstuff.ui.ViewMode;

class PhotoUploadField extends CustomField<byte[]>  {

    private final ImageService imageService;
    private final UiConfiguration uiConfiguration;

    private byte[] imageBytes;
    private boolean uploadError;

    private final Upload upload;
    private final Image image;

    public PhotoUploadField(
        String label,
        ViewMode viewMode,
        String alt,
        ImageService imageService,
        ElementService elementService,
        UiConfiguration uiConfiguration
    ) {

        this.imageService = imageService;
        this.uiConfiguration = uiConfiguration;

        uploadError = false;

        if(viewMode == ViewMode.LOCKED) {

            upload = null;

        } else {

            upload = new Upload();
            upload.setWidthFull();
            upload.setAcceptedFileTypes(
                imageService.getAcceptedImateFormats());
            upload.setMaxFiles(1);
            upload.setMaxFileSize(uiConfiguration.photoMaxFileSize());
            
            upload.setUploadHandler(UploadHandler.inMemory((metadata, data)-> {
                imageBytes = imageService.precessImage(
                    data,
                    uiConfiguration.finalPhotoFormat(),
                    uiConfiguration.finalPhotoWidht(),
                    uiConfiguration.finalPhotoHeight(),
                    uiConfiguration.finalPhotoQuality()
                );
                uploadError = imageBytes == null;
                renderImageBytes();
                setModelValue(imageBytes, true);
            }));

            upload.addFileRemovedListener(event -> {
                imageBytes = null;
                uploadError = false;
                renderImageBytes();
                setModelValue(imageBytes, true);
            });
        }

        image = new Image();
        image.setSrc(uiConfiguration.photoPlaceholder());
        image.setAlt(alt);
        image.setWidthFull();
        image.setHeight("auto");

        setLabel(label);

        var layout = new VerticalLayout(
            upload != null ? upload : elementService.noElement(),
            image
        );

        layout.setWidthFull();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        layout.setSpacing(true);
        layout.setPadding(false);
        layout.setMargin(false);

        add(layout);
    }

    private void renderImageBytes() {
        
        if(imageBytes != null) {
            image.setSrc(imageService.toImageSrc(imageBytes));
        } else {
            image.setSrc(uploadError 
                ? uiConfiguration.photoUploadFailedPlaceholder()
                : uiConfiguration.photoPlaceholder()
            );
        }
    }

    @Override
    protected void setPresentationValue(byte [] imageBytes) {

        this.imageBytes = imageBytes;
        uploadError = false;

        renderImageBytes();
    }

    @Override
    protected byte[] generateModelValue() {

        return imageBytes;
    }
}