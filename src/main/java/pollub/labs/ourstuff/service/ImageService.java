package pollub.labs.ourstuff.service;

import org.springframework.stereotype.Service;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.io.ByteArrayOutputStream;

@Service
public class ImageService {

    public String [] getAcceptedImateFormats() {
        
        return new String [] {
            "image/jpeg",
            "image/png",
            "image/bmp",
            "image/gif",
            "image/tiff"
        };
    }

    public byte [] precessImage(
        byte [] rawImage,
        String outputImageFormat,
        int outputImageWidth,
        int outputImageHeight,
        float outputImageQuality
    ) {

        try(
            ByteArrayInputStream in = new ByteArrayInputStream(rawImage);
            ByteArrayOutputStream out = new ByteArrayOutputStream();) {

                Thumbnails.of(in)
                    .size(outputImageWidth, outputImageHeight)
                    .crop(Positions.CENTER)
                    .outputFormat(outputImageFormat)
                    .outputQuality(outputImageQuality)
                    .toOutputStream(out);

                return out.toByteArray();
            
            } catch (IOException e) {
                return null;
            }
    }

    public String toImageSrc(byte [] imageBytes) {

        var base64 = Base64.getEncoder().encodeToString(imageBytes);
        return "data:image/png;base64," + base64;
    }
}