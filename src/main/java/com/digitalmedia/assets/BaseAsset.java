package com.digitalmedia.assets;

import java.io.File;

public abstract class BaseAsset implements Asset {

    protected String fileName;
    protected String filePath;

    public BaseAsset(String filePath) {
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
        if (!file.exists() || !file.isFile()) {
            return false;
        }
        return validateContent();
    }

    protected abstract boolean validateContent();
}
