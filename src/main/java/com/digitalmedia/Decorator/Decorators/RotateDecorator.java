package com.digitalmedia.Decorator.Decorators;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaDecorator;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.ImageOperation;
public class RotateDecorator extends MediaDecorator {

    private double angle;

    public RotateDecorator(MediaComponent mediaComponent, double angle) {
        super(mediaComponent);
        if (!mediaComponent.getMediaType().equals("IMAGE")) {
            throw new IllegalArgumentException("Rotation requires an image.");
        }
        this.angle = angle;
    }

    protected MediaOperation getOperationsDescription() {
        return new ImageOperation() {
            public BufferedImage apply(BufferedImage image) {

                double radians = Math.toRadians(angle);

                double sin = Math.abs(Math.sin(radians));
                double cos = Math.abs(Math.cos(radians));

                int newWidth = (int) Math.floor(
                        image.getWidth() * cos + image.getHeight() * sin
                );

                int newHeight = (int) Math.floor(
                        image.getHeight() * cos + image.getWidth() * sin
                );

                BufferedImage result = new BufferedImage(
                        newWidth,
                        newHeight,
                        BufferedImage.TYPE_INT_ARGB
                );

                Graphics2D g = result.createGraphics();

                AffineTransform transform = new AffineTransform();

                transform.translate(
                        (newWidth - image.getWidth()) / 2.0,
                        (newHeight - image.getHeight()) / 2.0
                );

                transform.rotate(
                        radians,
                        image.getWidth() / 2.0,
                        image.getHeight() / 2.0
                );

                g.drawImage(image, transform, null);
                g.dispose();

                return result;
            }

            public String getDescription() {
                return "Rotate: " + angle + " degrees";
            }
        };
    }
    
}
