package com.digitalmedia.adapters;

import assets.Asset;
import assets.VideoAsset;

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
        if (!validate()) {
            return "Invalid video";
        }

        return library.getVideoInfo(getFilePath());
    }

    @Override
    public String generatePreview() {
        return videoAsset.generatePreview();
    }
}
