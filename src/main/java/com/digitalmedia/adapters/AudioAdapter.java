package com.digitalmedia.adapters;

import assets.Asset;
import assets.AudioAsset;

public class AudioAdapter implements Asset {
    private AudioAsset audioAsset;
    private ExternalAudioLibrary library;

    public AudioAdapter(String filePath) {
        audioAsset = new AudioAsset(filePath);
        library = new ExternalAudioLibrary();
    }

    @Override
    public String getFileName() {
        return audioAsset.getFileName();
    }

    @Override
    public String getFilePath() {
        return audioAsset.getFilePath();
    }

    @Override
    public String getFileType() {
        return audioAsset.getFileType();
    }

    @Override
    public boolean validate() {
        return audioAsset.validate();
    }

    @Override
    public String extractMetadata() {
        if (!validate()) {
            return "Invalid audio";
        }

        return library.getAudioInfo(getFilePath());
    }

    @Override
    public String generatePreview() {
        return audioAsset.generatePreview();
    }
}