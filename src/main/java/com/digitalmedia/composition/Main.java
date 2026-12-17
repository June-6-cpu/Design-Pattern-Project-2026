
package com.digitalmedia.composition;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.VideoAsset;
import com.digitalmedia.assets.ImageAsset;
import com.digitalmedia.assets.AudioAsset;
import com.digitalmedia.assets.TextAsset;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // 1. CREATE ASSETS
        // =====================================

        Asset video = new VideoAsset("testFiles/movie.mp4");
        Asset image = new ImageAsset("testFiles/photo.png");
        Asset audio = new AudioAsset("testFiles/song.wav");
        Asset text = new TextAsset("testFiles/notes.txt");

        System.out.println("=== ASSET VALIDATION ===");
        System.out.println("Video valid: " + video.validate());
        System.out.println("Image valid: " + image.validate());
        System.out.println("Audio valid: " + audio.validate());
        System.out.println("Text valid: " + text.validate());


        // =====================================
        // 2. CREATE COMPOSITION MANAGER
        // =====================================

        CompositionManager manager =
                new CompositionManager("Birthday Project");


        // =====================================
        // 3. CREATE SCENES
        // =====================================

        Scene introduction = manager.createScene("Introduction");
        Scene mainEvent = manager.createScene("Main Event");

        Scene nestedScene =
                manager.createNestedScene(introduction, "Opening Montage");


        // =====================================
        // 4. CREATE TRACKS
        // =====================================

        Track videoTrack =
                manager.addTrack(introduction, "Video Track");

        Track audioTrack =
                manager.addTrack(introduction, "Audio Track");

        Track textTrack =
                manager.addTrack(introduction, "Text Track");

        Track montageTrack =
                manager.addTrack(nestedScene, "Montage Video Track");

        Track mainEventTrack =
                manager.addTrack(mainEvent, "Main Event Video Track");


        // =====================================
        // 5. CREATE LAYERS
        // =====================================

        Layer videoLayer =
                manager.addLayer(videoTrack, "Video Layer");

        Layer imageLayer =
                manager.addLayer(videoTrack, "Image Layer");

        Layer audioLayer =
                manager.addLayer(audioTrack, "Audio Layer");

        Layer textLayer =
                manager.addLayer(textTrack, "Text Layer");

        Layer montageLayer =
                manager.addLayer(montageTrack, "Montage Layer");

        Layer mainEventLayer =
                manager.addLayer(mainEventTrack, "Main Event Layer");


        // =====================================
        // 6. ADD CLIPS
        // =====================================

        Clip openingVideo = manager.addClip(
                videoLayer, "Opening Video", video, 0, 30);

        Clip secondVideo = manager.addClip(
                videoLayer, "Second Video", video, 30, 50);

        Clip backgroundImage = manager.addClip(
                imageLayer, "Background Image", image, 0, 60);

        Clip backgroundMusic = manager.addClip(
                audioLayer, "Background Music", audio, 0, 60);

        Clip titleText = manager.addClip(
                textLayer, "Opening Title", text, 5, 15);

        Clip montageClip = manager.addClip(
                montageLayer, "Montage Clip", video, 0, 10);

        Clip mainEventClip = manager.addClip(
                mainEventLayer, "Main Event Clip", video, 0, 40);


        // =====================================
        // 7. DISPLAY INITIAL COMPOSITION
        // =====================================

        System.out.println("\n=== INITIAL COMPOSITION ===");
        manager.displayComposition();


        // =====================================
        // 8. TIMELINE OPERATIONS
        // =====================================

        System.out.println("\n=== TIMELINE OPERATIONS ===");

        // Add a temporary clip.
        Clip temporaryClip = manager.addClip(
                imageLayer, "Temporary Clip", image, 60, 70);

        System.out.println("Temporary clip added.");

        // Remove the temporary clip.
        manager.removeClip(imageLayer, temporaryClip);

        System.out.println("Temporary clip removed.");

        // Move the second video clip.
        manager.moveClip(videoLayer, secondVideo, 40);

        System.out.println("Second video moved.");

        // Trim the beginning.
        manager.trimClipStart(videoLayer, secondVideo, 42);

        System.out.println("Second video start trimmed.");

        // Trim the end.
        manager.trimClipEnd(videoLayer, secondVideo, 48);

        System.out.println("Second video end trimmed.");

        // Reorder clips inside the video layer.
        manager.reorderClips(videoLayer, 0, 1);

        System.out.println("Video clips reordered.");


        // =====================================
        // 9. ENABLE / DISABLE LAYER
        // =====================================

        System.out.println("\n=== LAYER ENABLE/DISABLE TEST ===");

        manager.setLayerEnabled(audioLayer, false);

        System.out.println(
                "Audio layer enabled: " + audioLayer.isEnabled());

        manager.setLayerEnabled(audioLayer, true);

        System.out.println(
                "Audio layer enabled: " + audioLayer.isEnabled());


        // =====================================
        // 10. REORDER COMPOSITION CHILDREN
        // =====================================

        System.out.println("\n=== REORDER COMPOSITION TEST ===");

        manager.reorderChildren(videoTrack, 0, 1);

        System.out.println("Video track children reordered.");


        // =====================================
        // 11. TEST INVALID COMPOSITION STRUCTURES
        // =====================================

        System.out.println("\n=== INVALID STRUCTURE TESTS ===");

        // A Layer must not accept a Track.
        try {
            videoLayer.addChild(audioTrack);
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected Track inside Layer.");
        }

        // A Track must not accept a Clip directly.
        try {
            videoTrack.addChild(openingVideo);
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected Clip inside Track.");
        }

        // A Scene must not contain itself.
        try {
            introduction.addChild(introduction);
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly rejected circular composition.");
        }


        // =====================================
        // 12. DISPLAY FINAL COMPOSITION
        // =====================================

        System.out.println("\n=== FINAL COMPOSITION ===");
        manager.displayComposition();


        // =====================================
        // 13. DISPLAY UPDATED CLIP INFORMATION
        // =====================================

        System.out.println("\n=== UPDATED CLIP ===");
        secondVideo.display("    ");

        System.out.println("\n=== DEMONSTRATION COMPLETE ===");
    }
}
