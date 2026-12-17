package com.digitalmedia.Decorator.Decorators;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaDecorator;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.ImageOperation;


public class CropDecorator extends MediaDecorator {

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public CropDecorator(MediaComponent mediaComponent, int x, int y, int width, int height) {
        super(mediaComponent);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
         if (mediaComponent.getMediaType().equals("IMAGE") == false) {
            throw new IllegalArgumentException("Cropping requires an image.");
        }

        if (x < 0 || y < 0 || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid crop dimensions.");
        }
    }
    protected MediaOperation getOperationsDescription(){

        return new ImageOperation() {
            public BufferedImage apply(BufferedImage image) {
                if (x + width > image.getWidth() || y + height > image.getHeight()) {
                    throw new IllegalArgumentException("Crop dimensions exceed image bounds.");
                }
                BufferedImage croppedImage = image.getSubimage(x, y, width, height);
                BufferedImage newImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = newImage.createGraphics();
                g.drawImage(croppedImage, 0, 0, null);
                g.dispose();
                return newImage;
            }
            public String getDescription() {
                return "Crop: (" + x + ", " + y + ", " + width + ", " + height + ")";
            }
        };

    }
    
}
