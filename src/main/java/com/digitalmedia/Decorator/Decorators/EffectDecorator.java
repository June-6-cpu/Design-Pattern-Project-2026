package com.digitalmedia.Decorator.Decorators;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaDecorator;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.ImageOperation;

public class EffectDecorator extends MediaDecorator {

    private final String effect;

    public EffectDecorator(MediaComponent media, String effect) {

        super(media);

        if (!media.getMediaType().equals("IMAGE")) {
            throw new IllegalArgumentException(
                    "Image effects require an image."
            );
        }

        this.effect = effect.toLowerCase();

        if (!this.effect.equals("grayscale")) {
            throw new IllegalArgumentException(
                    "Unsupported effect: " + effect
            );
        }
    }

    @Override
    protected MediaOperation getOperationsDescription() {

        return new ImageOperation() {

            @Override
            public BufferedImage apply(BufferedImage image) {

                ColorConvertOp operation = new ColorConvertOp(
                        ColorSpace.getInstance(ColorSpace.CS_GRAY),
                        null
                );

                return operation.filter(image, null);
            }

            @Override
            public String getDescription() {
                return "Apply " + effect + " effect";
            }
        };
    }
}

