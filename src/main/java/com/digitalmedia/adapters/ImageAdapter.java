package com.digitalmedia.adapters;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.ImageAsset;

public class ImageAdapter implements Asset {

    private ImageAsset imageAsset;
    private ExternalImageLibrary library;

    public ImageAdapter(String filePath) {
        imageAsset = new ImageAsset(filePath);
        library = new ExternalImageLibrary();
    }

    @Override
    public String getFileName() {
        return imageAsset.getFileName();
    }

    @Override
    public String getFilePath() {
        return imageAsset.getFilePath();
    }

    @Override
    public String getFileType() {
        return imageAsset.getFileType();
    }

    @Override
    public boolean validate() {
        return imageAsset.validate();
    }

    @Override
    public String extractMetadata() {
        if (!validate())
            return "Invalid image";
        int[] d = library.getDimensions(getFilePath());
        return "Width: " + d[0] + ", Height: " + d[1];
    }

    @Override
    public String generatePreview() {
        if (!validate())
            return "Cannot generate preview: Invalid image";
        return "Image Preview: " + getFileName() + " " + library.renderThumbnail(getFilePath(), 200, 200);
    }
}