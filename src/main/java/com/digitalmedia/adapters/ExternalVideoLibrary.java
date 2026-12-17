package com.digitalmedia.adapters;

public class ExternalVideoLibrary {
    public static class StreamInfo {
        public final String codec;
        public final int frameCount;
        public final double fps;

        public StreamInfo(String c, int f, double r) {
            codec = c;
            frameCount = f;
            fps = r;
        }
    }

    public StreamInfo probe(String path) {
        return new StreamInfo("h264", 3600, 30.0);
    }

    public String grabFrame(String path, int atSecond) {
        return "[frame at " + atSecond + "s of " + path + "]";
    }
}