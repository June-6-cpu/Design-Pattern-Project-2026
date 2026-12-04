package assets;

import java.io.File;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ImageAsset extends BaseAsset {

    private int width;
    private int height;

    public ImageAsset(String filePath) {
        super(filePath);
    }

    @Override
    public String getFileType() {
        return "Image";
    }

    @Override
    public boolean validate() {
        try {
            File file = new File(filePath);

            if (!file.exists() || !file.isFile()) {
                return false;
            }

            BufferedImage image = ImageIO.read(file);

            return image != null;

        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String extractMetadata() {
        try {
            BufferedImage image = ImageIO.read(new File(filePath));

            if (image == null) {
                return "Invalid image";
            }

            width = image.getWidth();
            height = image.getHeight();

            return "Width: " + width +
                    ", Height: " + height;

        } catch (Exception e) {
            return "Could not extract image metadata";
        }
    }

    @Override
    public String generatePreview() {
        if (!validate()) {
            return "Cannot generate preview: Invalid image";
        }

        extractMetadata();

        return "Image Preview: " + fileName +
                " (" + width + " x " + height + ")";
    }

}
