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
        // 2. CREATE CLIPS
        // =====================================

        Clip openingVideo = new Clip(
                "Opening Video", video, 0, 30);

        Clip secondVideo = new Clip(
                "Second Video", video, 30, 50);

        Clip backgroundImage = new Clip(
                "Background Image", image, 0, 60);

        Clip backgroundMusic = new Clip(
                "Background Music", audio, 0, 60);

        Clip titleText = new Clip(
                "Opening Title", text, 5, 15);

        // =====================================
        // 3. CREATE LAYERS
        // =====================================

        Layer videoLayer = new Layer("Video Layer");
        Layer imageLayer = new Layer("Image Layer");
        Layer audioLayer = new Layer("Audio Layer");
        Layer textLayer = new Layer("Text Layer");

        // =====================================
        // 4. CREATE TRACKS
        // =====================================

        Track videoTrack = new Track("Video Track");
        Track audioTrack = new Track("Audio Track");
        Track textTrack = new Track("Text Track");

        // =====================================
        // 5. CREATE SCENES
        // =====================================

        Scene introduction = new Scene("Introduction");
        Scene mainEvent = new Scene("Main Event");
        Scene nestedScene = new Scene("Opening Montage");

        // =====================================
        // 6. BUILD THE COMPOSITION TREE
        // =====================================

        // Add clips to layers.
        videoLayer.addChild(openingVideo);
        videoLayer.addChild(secondVideo);

        imageLayer.addChild(backgroundImage);
        audioLayer.addChild(backgroundMusic);
        textLayer.addChild(titleText);

        // Add layers to tracks.
        videoTrack.addChild(videoLayer);
        videoTrack.addChild(imageLayer);

        audioTrack.addChild(audioLayer);
        textTrack.addChild(textLayer);

        // Add tracks to scenes.
        introduction.addChild(videoTrack);
        introduction.addChild(audioTrack);
        introduction.addChild(textTrack);

        // Demonstrate a nested scene containing actual media.

        Layer montageLayer = new Layer("Montage Layer");

        Clip montageClip = new Clip(
                "Montage Clip", video, 0, 10);

        montageLayer.addChild(montageClip);

        Track montageTrack = new Track("Montage Video Track");

        montageTrack.addChild(montageLayer);

        nestedScene.addChild(montageTrack);

        introduction.addChild(nestedScene);

    

        // Create another scene.
        Track mainEventTrack = new Track("Main Event Video Track");
        Layer mainEventLayer = new Layer("Main Event Layer");

        Clip mainEventClip = new Clip(
                "Main Event Clip", video, 0, 40);

        mainEventLayer.addChild(mainEventClip);
        mainEventTrack.addChild(mainEventLayer);
        mainEvent.addChild(mainEventTrack);

        // =====================================
        // 7. CREATE THE PROJECT
        // =====================================

        CompositionManager manager = new CompositionManager("Birthday Project");

        manager.addScene(introduction);
        manager.addScene(mainEvent);

        // =====================================
        // 8. DISPLAY INITIAL COMPOSITION
        // =====================================

        System.out.println("\n=== INITIAL COMPOSITION ===");
        manager.displayComposition();

        // =====================================
        // 9. TIMELINE OPERATIONS
        // =====================================

        Timeline timeline = new Timeline();

        // Add a temporary clip.
        Clip temporaryClip = new Clip(
                "Temporary Clip", image, 60, 70);

        timeline.addClip(imageLayer, temporaryClip);

        // Remove the temporary clip.
        timeline.removeClip(imageLayer, temporaryClip);

        // Move the second video clip.
        timeline.moveClip(videoLayer, secondVideo, 40);

        // Trim the beginning.
        timeline.trimClipStart(videoLayer, secondVideo, 42);

        // Trim the end.
        timeline.trimClipEnd(videoLayer, secondVideo, 48);

        // Reorder the clips inside the video layer.
        timeline.reorderClips(videoLayer, 0, 1);

        // =====================================
        // 10. ENABLE / DISABLE LAYER
        // =====================================

        System.out.println("\n=== LAYER ENABLE/DISABLE TEST ===");

        audioLayer.disable();
        System.out.println(
                "Audio layer enabled: " + audioLayer.isEnabled());

        audioLayer.enable();
        System.out.println(
                "Audio layer enabled: " + audioLayer.isEnabled());

        // =====================================
        // TEST INVALID COMPOSITION STRUCTURES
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
        // 11. DISPLAY FINAL COMPOSITION
        // =====================================

        System.out.println("\n=== FINAL COMPOSITION ===");
        manager.displayComposition();

        // =====================================
        // 12. DISPLAY UPDATED CLIP INFORMATION
        // =====================================

        System.out.println("\n=== UPDATED CLIP ===");
        secondVideo.display("    ");

        System.out.println("\n=== DEMONSTRATION COMPLETE ===");
    }
}
