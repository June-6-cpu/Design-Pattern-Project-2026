package assets;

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
    public boolean validate() {
        try {
            File file = new File(filePath);

            if (!file.exists() || !file.isFile()) {
                return false;
            }

            AudioSystem.getAudioFileFormat(file);

            return true;

        } catch (Exception e) {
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

            duration = (long) (audio.getFrameLength() / format.getFrameRate());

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
