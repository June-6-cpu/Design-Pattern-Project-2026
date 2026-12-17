package com.digitalmedia.assets;

import java.io.File;

public class VideoAsset extends BaseAsset {
    private String format;

    public VideoAsset(String filePath) {
        super(filePath);
    }

    @Override
    public String getFileType() {
        return "Video";
    }

    @Override
    protected boolean validateContent() {
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".mp4") ||
                lowerName.endsWith(".avi") ||
                lowerName.endsWith(".mov") ||
                lowerName.endsWith(".mkv");
    }

    @Override
    public String extractMetadata() {
        File file = new File(filePath);

        if (!validate()) {
            return "Invalid video";
        }

        format = fileName.substring(fileName.lastIndexOf(".") + 1);

        return "Format: " + format +
                ", File Size: " + file.length() + " bytes";
    }

    @Override
    public String generatePreview() {
        if (!validate()) {
            return "Cannot generate preview: Invalid video";
        }

        extractMetadata();

        return "Video Preview: " + fileName +
                "\nFormat: " + format +
                "\nFile Size: " + new File(filePath).length() + " bytes";
    }
}
