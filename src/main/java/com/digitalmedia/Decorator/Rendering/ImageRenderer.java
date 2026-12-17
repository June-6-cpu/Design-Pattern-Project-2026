package com.digitalmedia.Decorator.Rendering;
import com.digitalmedia.Decorator.*;
import com.digitalmedia.Decorator.OperationInterfaces.ImageOperation;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class ImageRenderer {

    public BufferedImage render(MediaComponent media)
            throws IOException {

        if (!media.getMediaType().equals("IMAGE")) {
            throw new IllegalArgumentException(
                    "ImageRenderer only supports images."
            );
        }

        BufferedImage image = ImageIO.read(
                media.getOriginalPath().toFile()
        );

        if (image == null) {
            throw new IOException("Cannot read original image.");
        }

        for (MediaOperation operation : media.getOperations()) {

            if (!(operation instanceof ImageOperation)) {
                throw new IllegalArgumentException(
                        "Invalid operation for image: "
                                + operation.getDescription()
                );
            }

            ImageOperation imageOperation =
                    (ImageOperation) operation;

            image = imageOperation.apply(image);

            System.out.println(
                    "Applied: " + operation.getDescription()
            );
        }

        return image;
    }

    public void export(
            BufferedImage image,
            String outputPath
    ) throws IOException {

        Path path = Path.of(outputPath);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');

        if (dot <= 0 || dot == name.length() - 1) {
            throw new IOException("Please specify an image extension.");
        }

        String format = name.substring(dot + 1);

        // JPEG cannot store transparency.
        if (format.equalsIgnoreCase("jpg")
                || format.equalsIgnoreCase("jpeg")) {

            BufferedImage rgbImage = new BufferedImage(
                    image.getWidth(),
                    image.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g = rgbImage.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();

            image = rgbImage;
        }

        if (!ImageIO.write(image, format, path.toFile())) {
            throw new IOException("Unsupported image format: " + format);
        }

        System.out.println("Image exported to: " + path);
    }

    public void renderAndExport(
            MediaComponent media,
            String outputPath
    ) throws IOException {

        BufferedImage result = render(media);

        export(result, outputPath);
    }
}
