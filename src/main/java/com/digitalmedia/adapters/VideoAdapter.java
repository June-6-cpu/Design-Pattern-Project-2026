package com.digitalmedia.adapters;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.VideoAsset;

public class VideoAdapter implements Asset {

    private VideoAsset videoAsset;
    private ExternalVideoLibrary library;

    public VideoAdapter(String filePath) {
        videoAsset = new VideoAsset(filePath);
        library = new ExternalVideoLibrary();
    }

    @Override
    public String getFileName() {
        return videoAsset.getFileName();
    }

    @Override
    public String getFilePath() {
        return videoAsset.getFilePath();
    }

    @Override
    public String getFileType() {
        return videoAsset.getFileType();
    }

    @Override
    public boolean validate() {
        return videoAsset.validate();
    }

    @Override
    public String extractMetadata() {
        if (!validate())
            return "Invalid video";
        ExternalVideoLibrary.StreamInfo s = library.probe(getFilePath());
        long seconds = Math.round(s.frameCount / s.fps); // frames / fps -> duration
        return "Codec: " + s.codec + ", Duration: " + seconds + " seconds, FPS: " + s.fps;
    }

    @Override
    public String generatePreview() {
        if (!validate())
            return "Cannot generate preview: Invalid video";
        return "Video Preview: " + getFileName() + " " + library.grabFrame(getFilePath(), 1);
    }
}
