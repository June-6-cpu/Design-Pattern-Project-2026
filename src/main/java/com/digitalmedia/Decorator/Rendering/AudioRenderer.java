package com.digitalmedia.Decorator.Rendering;

import com.digitalmedia.Decorator.*;
import com.digitalmedia.Decorator.OperationInterfaces.AudioOperation;
import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AudioRenderer {

    public AudioInputStream loadAudio(String originalPath)
            throws Exception {

        File file = new File(originalPath);

        if (!file.exists()) {
            throw new IOException("Original audio file not found.");
        }

        return AudioSystem.getAudioInputStream(file);
    }

    // Applies a volume multiplier to 16-bit PCM audio.
    public static AudioInputStream changeVolume(
            AudioInputStream audio,
            double volume
    ) throws Exception {

        AudioFormat sourceFormat = audio.getFormat();

        AudioFormat targetFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                sourceFormat.getSampleRate(),
                16,
                sourceFormat.getChannels(),
                sourceFormat.getChannels() * 2,
                sourceFormat.getSampleRate(),
                false
        );

        AudioInputStream pcmAudio =
                AudioSystem.getAudioInputStream(targetFormat, audio);

        byte[] data = pcmAudio.readAllBytes();
        pcmAudio.close();

        // Each sample is a signed 16-bit value.
        for (int i = 0; i + 1 < data.length; i += 2) {

            int low = data[i] & 0xFF;
            int high = data[i + 1];

            short sample = (short) ((high << 8) | low);

            int adjusted = (int) Math.round(sample * volume);

            // Prevent values from exceeding the 16-bit range.
            adjusted = Math.max(
                    Short.MIN_VALUE,
                    Math.min(Short.MAX_VALUE, adjusted)
            );

            data[i] = (byte) (adjusted & 0xFF);
            data[i + 1] = (byte) ((adjusted >> 8) & 0xFF);
        }

        ByteArrayInputStream input =
                new ByteArrayInputStream(data);

        long frameLength =
                data.length / targetFormat.getFrameSize();

        return new AudioInputStream(
                input,
                targetFormat,
                frameLength
        );
    }

    public void renderAndExport(
            MediaComponent media,
            String outputPath
    ) throws Exception {

        if (!media.getMediaType().equals("AUDIO")) {
            throw new IllegalArgumentException(
                    "AudioRenderer only supports audio."
            );
        }

        AudioInputStream audio =
                loadAudio(media.getOriginalPath().toString());

        try {

            for (MediaOperation operation : media.getOperations()) {

                if (!(operation instanceof AudioOperation)) {
                    throw new IllegalArgumentException(
                            "Invalid operation for audio: "
                                    + operation.getDescription()
                    );
                }

                AudioOperation audioOperation =
                        (AudioOperation) operation;

                AudioInputStream previous = audio;

                audio = audioOperation.apply(audio);

                if (audio != previous) {
                    previous.close();
                }

                System.out.println(
                        "Applied: " + operation.getDescription()
                );
            }

            export(audio, outputPath);

        } finally {
            audio.close();
        }
    }

    public void export(
            AudioInputStream audio,
            String outputPath
    ) throws Exception {

        Path path = Path.of(outputPath);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        int result = AudioSystem.write(
                audio,
                AudioFileFormat.Type.WAVE,
                path.toFile()
        );

        if (result <= 0) {
            throw new IOException("Could not export WAV audio.");
        }

        System.out.println("Audio exported to: " + path);
    }
}

