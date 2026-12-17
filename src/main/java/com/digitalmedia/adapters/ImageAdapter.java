package com.digitalmedia.adapters;

import assets.Asset;
import assets.ImageAsset;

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
        if (!validate()) {
            return "Invalid image";
        }

        return library.getImageInfo(getFilePath());
    }

    @Override
    public String generatePreview() {
        return imageAsset.generatePreview();
    }
}