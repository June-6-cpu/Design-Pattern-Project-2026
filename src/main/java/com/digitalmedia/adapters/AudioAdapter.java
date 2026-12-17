package com.digitalmedia.adapters;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.AudioAsset;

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
        if (!validate())
            return "Invalid audio";
        ExternalAudioLibrary.AudioTags t = library.readAudioTags(getFilePath());
        long seconds = t.durationMs / 1000; // ms -> s
        int hz = (int) Math.round(t.sampleRateKHz * 1000); // kHz -> Hz
        int channels = t.channelMode.equals("mono") ? 1 : 2;
        return "Duration: " + seconds + " seconds, Sample Rate: " + hz + " Hz, Channels: " + channels;
    }

    @Override
    public String generatePreview() {
        if (!validate())
            return "Cannot generate preview: Invalid audio";
        return "Audio Preview: " + getFileName() + " | " + library.renderWaveform(getFilePath(), 20);
    }
}