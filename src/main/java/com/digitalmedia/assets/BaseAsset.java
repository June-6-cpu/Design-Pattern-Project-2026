package com.digitalmedia.assets;

import java.io.File;

public abstract class BaseAsset implements Asset {

    protected String fileName;
    protected String filePath;

    public BaseAsset(String filePath) {
        if (filePath == null || filePath.isBlank())
            throw new IllegalArgumentException("File path cannot be empty");
        this.filePath = filePath;
        this.fileName = new File(filePath).getName();
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    @Override
    public final boolean validate() {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile() || file.length() == 0) {
            return false;
        }
        return validateContent();
    }

    protected abstract boolean validateContent();
}
