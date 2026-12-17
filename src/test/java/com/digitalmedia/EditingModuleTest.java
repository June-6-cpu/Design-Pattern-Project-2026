package com.digitalmedia;

import com.digitalmedia.Command.*;
import com.digitalmedia.Decorator.*;
import com.digitalmedia.Decorator.Decorators.VideoEditDecorator;
import com.digitalmedia.Decorator.Rendering.MediaRenderer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class EditingModuleTest {

    public static void main(String[] args) throws Exception {

        MediaRenderer renderer = new MediaRenderer();

        // =====================================
        // 1. IMAGE EDITING TEST
        // =====================================

        System.out.println("===== IMAGE EDITING TEST =====");

        Path imagePath = Path.of("testFiles/photo.png");
        byte[] originalImage = Files.readAllBytes(imagePath);

        OriginalMedia image =
                new OriginalMedia(imagePath, "IMAGE");

        Editor imageEditor = new Editor(image);

        // Crop
        imageEditor.executeCommand(
                new CropCommand(imageEditor, 10, 10, 200, 200)
        );

        if (imageEditor.getCurrentMedia().getOperations().size() != 1) {
            throw new AssertionError("Crop failed.");
        }

        System.out.println("PASSED: Crop applied.");

        // Rotate
        imageEditor.executeCommand(
                new RotateCommand(imageEditor, 90)
        );

        if (imageEditor.getCurrentMedia().getOperations().size() != 2) {
            throw new AssertionError("Rotation failed.");
        }

        System.out.println("PASSED: Rotation applied.");

        // Text overlay
        imageEditor.executeCommand(
                new AddTextCommand(imageEditor, "Hello World", 50, 50)
        );

        // Effect
        imageEditor.executeCommand(
                new ApplyEffectCommand(imageEditor, "grayscale")
        );

        if (imageEditor.getCurrentMedia().getOperations().size() != 4) {
            throw new AssertionError("Text or effect failed.");
        }

        System.out.println("PASSED: Text overlay applied.");
        System.out.println("PASSED: Grayscale effect applied.");

        // Undo last operation
        imageEditor.undo();

        if (imageEditor.getCurrentMedia().getOperations().size() != 3) {
            throw new AssertionError("Undo failed.");
        }

        if (!imageEditor.getHistory().canRedo()) {
            throw new AssertionError("Redo should be available after undo.");
        }

        System.out.println("PASSED: Undo restored previous editing state.");

        // Redo last operation
        imageEditor.redo();

        if (imageEditor.getCurrentMedia().getOperations().size() != 4) {
            throw new AssertionError("Redo failed.");
        }

        System.out.println("PASSED: Redo restored the edit.");

        // Render edited image
        renderer.render(
                imageEditor.getCurrentMedia(),
                "testFiles/edited_photo.png"
        );

        // Verify original image was not modified
        byte[] imageAfterEditing = Files.readAllBytes(imagePath);

        if (!Arrays.equals(originalImage, imageAfterEditing)) {
            throw new AssertionError("Original image was modified.");
        }

        System.out.println("PASSED: Original image remains unchanged.");

        System.out.println("\nImage Editing History:");

        imageEditor.getHistory().getHistoryLog()
                .forEach(System.out::println);


        // =====================================
        // 2. AUDIO EDITING TEST
        // =====================================

        System.out.println("\n===== AUDIO EDITING TEST =====");

        Path audioPath = Path.of("testFiles/song.wav");
        byte[] originalAudio = Files.readAllBytes(audioPath);

        OriginalMedia audio =
                new OriginalMedia(audioPath, "AUDIO");

        Editor audioEditor = new Editor(audio);

        audioEditor.executeCommand(
                new VolumeCommand(audioEditor, 0.5)
        );

        if (audioEditor.getCurrentMedia().getOperations().size() != 1) {
            throw new AssertionError("Volume adjustment failed.");
        }

        System.out.println("PASSED: Volume adjustment applied.");

        // Test audio undo
        audioEditor.undo();

        if (!audioEditor.getCurrentMedia().getOperations().isEmpty()) {
            throw new AssertionError("Audio undo failed.");
        }

        System.out.println("PASSED: Audio undo.");

        // Test audio redo
        audioEditor.redo();

        if (audioEditor.getCurrentMedia().getOperations().size() != 1) {
            throw new AssertionError("Audio redo failed.");
        }

        System.out.println("PASSED: Audio redo.");

        renderer.render(
                audioEditor.getCurrentMedia(),
                "testFiles/edited_audio.wav"
        );

        byte[] audioAfterEditing = Files.readAllBytes(audioPath);

        if (!Arrays.equals(originalAudio, audioAfterEditing)) {
            throw new AssertionError("Original audio was modified.");
        }

        System.out.println("PASSED: Original audio remains unchanged.");


        // =====================================
        // 3. VIDEO EDITING TEST
        // =====================================

        System.out.println("\n===== VIDEO EDITING TEST =====");

        Path videoPath = Path.of("testFiles/movie.mp4");
        byte[] originalVideo = Files.readAllBytes(videoPath);

        OriginalMedia video =
                new OriginalMedia(videoPath, "VIDEO");

        VideoEditDecorator editedVideo =
                new VideoEditDecorator(video, "Trim video");

        editedVideo = new VideoEditDecorator(
                editedVideo, "Rotate video 90 degrees"
        );

        editedVideo = new VideoEditDecorator(
                editedVideo, "Add text overlay"
        );

        if (editedVideo.getOperations().size() != 3) {
            throw new AssertionError("Video editing failed.");
        }

        renderer.render(
                editedVideo,
                "testFiles/video_report.txt"
        );

        System.out.println("PASSED: Video editing decorators applied.");

        byte[] videoAfterEditing = Files.readAllBytes(videoPath);

        if (!Arrays.equals(originalVideo, videoAfterEditing)) {
            throw new AssertionError("Original video was modified.");
        }

        System.out.println("PASSED: Original video remains unchanged.");


        // =====================================
        // 4. FINAL RESULT
        // =====================================

        System.out.println("\n=================================");
        System.out.println("ALL EDITING MODULE TESTS PASSED!");
        System.out.println("Decorator pattern verified.");
        System.out.println("Command pattern verified.");
        System.out.println("Undo and redo verified.");
        System.out.println("Original media preservation verified.");
        System.out.println("=================================");
    }
}
