package com.digitalmedia.Decorator.Decorators;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaDecorator;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.ImageOperation;

public class TextOverlayDecorator extends MediaDecorator {

    private final String text;
    private final int x;
    private final int y;

    public TextOverlayDecorator(
            MediaComponent media,
            String text,
            int x,
            int y) {

        super(media);

        if (!media.getMediaType().equals("IMAGE")) {
            throw new IllegalArgumentException(
                    "This text overlay decorator requires an image."
            );
        }

        this.text = text;
        this.x = x;
        this.y = y;
    }

    @Override
    protected MediaOperation getOperationsDescription() {

        return new ImageOperation() {

            @Override
            public BufferedImage apply(BufferedImage image) {

                BufferedImage result = new BufferedImage(
                        image.getWidth(),
                        image.getHeight(),
                        BufferedImage.TYPE_INT_ARGB
                );

                Graphics2D g = result.createGraphics();

                g.drawImage(image, 0, 0, null);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 30));
                g.drawString(text, x, y);

                g.dispose();

                return result;
            }

            @Override
            public String getDescription() {
                return "Add text: " + text;
            }
        };
    }
}