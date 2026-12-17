package com.digitalmedia.adapters;

public class ExternalAudioLibrary {
    public static class AudioTags {
        public final long durationMs;
        public final double sampleRateKHz;
        public final String channelMode; // "mono" or "stereo"

        public AudioTags(long d, double s, String c) {
            durationMs = d;
            sampleRateKHz = s;
            channelMode = c;
        }
    }

    public AudioTags readAudioTags(String path) {
        return new AudioTags(215000, 44.1, "stereo");
    }

    public String renderWaveform(String path, int bars) {
        return "Waveform " + "|".repeat(bars);
    }
}