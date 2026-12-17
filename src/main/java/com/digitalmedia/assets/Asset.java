package com.digitalmedia.assets;

public interface Asset {

    String getFileName();

    String getFilePath();

    String getFileType();

    boolean validate();

    String extractMetadata();

    String generatePreview();
}
