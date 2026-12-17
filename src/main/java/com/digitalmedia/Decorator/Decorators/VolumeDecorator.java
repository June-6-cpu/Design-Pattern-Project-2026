package com.digitalmedia.Decorator.Decorators;
import com.digitalmedia.Decorator.Rendering.AudioRenderer;
import javax.sound.sampled.AudioInputStream;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaDecorator;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.AudioOperation;

public class VolumeDecorator extends MediaDecorator {

    private final double volume;

    public VolumeDecorator(MediaComponent media, double volume) {

        super(media);

        if (!media.getMediaType().equals("AUDIO")) {
            throw new IllegalArgumentException(
                    "Volume adjustment requires audio."
            );
        }

        if (volume < 0) {
            throw new IllegalArgumentException(
                    "Volume cannot be negative."
            );
        }

        this.volume = volume;
    }

    @Override
    protected MediaOperation getOperationsDescription() {

        return new AudioOperation() {

            @Override
            public AudioInputStream apply(AudioInputStream audio)
                    throws Exception {

                return AudioRenderer.changeVolume(audio, volume);
            }

            @Override
            public String getDescription() {
                return "Adjust volume by multiplier " + volume;
            }
        };
    }
}

