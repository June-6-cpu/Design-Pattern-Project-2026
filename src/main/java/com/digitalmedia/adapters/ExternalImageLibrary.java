package com.digitalmedia.adapters;

public class ExternalImageLibrary {
    /** returns {width, height} */
    public int[] getDimensions(String path) {
        return new int[] { 1920, 1080 };
    }

    public String renderThumbnail(String path, int w, int h) {
        return "[thumbnail " + w + "x" + h + " of " + path + "]";
    }
}