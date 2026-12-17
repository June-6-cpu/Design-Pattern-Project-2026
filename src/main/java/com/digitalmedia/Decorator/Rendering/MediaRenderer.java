package com.digitalmedia.Decorator.Rendering;

import com.digitalmedia.Decorator.MediaComponent;


public class MediaRenderer {

    private final ImageRenderer imageRenderer;
    private final AudioRenderer audioRenderer;
    private final VideoRenderer videoRenderer;

    public MediaRenderer() {

        imageRenderer = new ImageRenderer();
        audioRenderer = new AudioRenderer();
        videoRenderer = new VideoRenderer();
    }

    public void render(
            MediaComponent media,
            String outputPath
    ) throws Exception {

        switch (media.getMediaType()) {

            case "IMAGE":
                imageRenderer.renderAndExport(media, outputPath);
                break;

            case "AUDIO":
                audioRenderer.renderAndExport(media, outputPath);
                break;

            case "VIDEO":
                videoRenderer.renderAndExport(media, outputPath);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported media type: "
                                + media.getMediaType()
                );
        }
    }
}
