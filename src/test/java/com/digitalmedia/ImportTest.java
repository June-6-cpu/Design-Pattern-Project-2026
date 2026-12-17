package com.digitalmedia;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.importers.*;
import java.util.ArrayList;
import java.util.List;

public class ImportTest {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS: " : "FAIL: ") + name);
        if (ok)
            passed++;
        else
            failed++;
    }

    static boolean throwsOnImport(AssetImporter imp, String path) {
        try {
            imp.importAsset(path);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static boolean throwsOnLookup(String path) {
        try {
            ImporterRegistry.forFile(path);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        List<Asset> imported = new ArrayList<>();

        String[][] valid = {
                { "testFiles/photo.png", "Image" }, { "testFiles/song.wav", "Audio" },
                { "testFiles/movie.mp4", "Video" }, { "testFiles/notes.txt", "Text" } };
        for (String[] v : valid) {
            Asset a = ImporterRegistry.forFile(v[0]).importAsset(v[0]);
            imported.add(a);
            check(v[1] + " imports", a.getFileType().equals(v[1]));
            System.out.println("  metadata: " + a.extractMetadata());
            System.out.println("  preview:  " + a.generatePreview());
        }
        check("4 assets imported", imported.size() == 4);

        check("missing file rejected", throwsOnImport(new ImageImporter(), "testFiles/nope.png"));
        check("fake png rejected", throwsOnImport(new ImageImporter(), "testFiles/fake.png"));
        check("empty mp4 rejected", throwsOnImport(new VideoImporter(), "testFiles/empty.mp4"));
        check("wrong extension for text rejected", throwsOnImport(new TextImporter(), "testFiles/photo.png"));
        check("unsupported format rejected", throwsOnLookup("testFiles/data.xyz"));

        System.out.println("\nPassed: " + passed + ", Failed: " + failed);
    }
}