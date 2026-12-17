package com.digitalmedia.importers;

import java.util.Map;

public class ImporterRegistry {
    private static final Map<String, AssetImporter> IMPORTERS = Map.of(
            "png", new ImageImporter(), "jpg", new ImageImporter(),
            "wav", new AudioImporter(), "aiff", new AudioImporter(),
            "mp4", new VideoImporter(), "avi", new VideoImporter(),
            "txt", new TextImporter());

    public static AssetImporter forFile(String path) {
        int dot = path.lastIndexOf('.');
        if (dot < 0)
            throw new IllegalArgumentException("No extension: " + path);
        AssetImporter imp = IMPORTERS.get(path.substring(dot + 1).toLowerCase());
        if (imp == null)
            throw new IllegalArgumentException("Unsupported format: " + path);
        return imp;
    }
}