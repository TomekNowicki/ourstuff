package pollub.labs.ourstuff.config;

import org.springframework.context.annotation.PropertySource;
import org.springframework.boot.context.properties.ConfigurationProperties;

@PropertySource("classpath:ourstuff.properties")
@ConfigurationProperties(prefix = "ui")
public record UiConfiguration(
    String banner,
    String maxWidth,
    String marginStyle,
    int notificationDuration,
    int photoMaxFileSize,
    String photoPlaceholder,
    String photoUploadFailedPlaceholder,
    String finalPhotoFormat,
    Float finalPhotoQuality,
    int finalPhotoWidht,
    int finalPhotoHeight,
    int infoMinRows,
    int infoMaxRows  
) {}