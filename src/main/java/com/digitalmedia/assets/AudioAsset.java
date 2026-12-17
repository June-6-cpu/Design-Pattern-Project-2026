package com.digitalmedia.assets;

import java.io.File;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;

public class AudioAsset extends BaseAsset {
    private long duration;
    private float sampleRate; // audio quality
    private int channels;

    public AudioAsset(String filePath) {
        super(filePath);
    }

    @Override
    public String getFileType() {
        return "Audio";
    }

    /** Supports only formats readable by javax.sound.sampled (WAV, AIFF, AU). */
    @Override
    protected boolean validateContent() {
        try {
            AudioSystem.getAudioFileFormat(new File(filePath));
            return true;
        } catch (Exception e) {
            System.out.println("Audio error: " + e);
            return false;
        }
    }

    @Override
    public String extractMetadata() {

        try (
                AudioInputStream audio = AudioSystem.getAudioInputStream(new File(filePath))) {

            AudioFormat format = audio.getFormat();

            sampleRate = format.getSampleRate();
            channels = format.getChannels();

            long frames = audio.getFrameLength();
            float rate = format.getFrameRate();
            duration = (frames > 0 && rate > 0) ? (long) (frames / rate) : 0;

            return "Duration: " + duration + " seconds"
                    + ", Sample Rate: " + sampleRate + " Hz"
                    + ", Channels: " + channels;

        } catch (Exception e) {
            return "Could not extract audio metadata";
        }
    }

    @Override
    public String generatePreview() {
        if (!validate()) {
            return "Cannot generate preview: Invalid audio";
        }

        extractMetadata();

        return "Audio Preview: " + fileName
                + " | Duration: " + duration + " seconds";
    }
}
