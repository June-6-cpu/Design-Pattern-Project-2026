
package com.digitalmedia;

import com.digitalmedia.Command.*;
import com.digitalmedia.Decorator.*;
import com.digitalmedia.Decorator.Decorators.VideoEditDecorator;
import com.digitalmedia.Decorator.Rendering.MediaRenderer;

import java.nio.file.Path;

public class EditingModuleTest {

    public static void main(String[] args) throws Exception {

        MediaRenderer renderer = new MediaRenderer();

        // =====================================
        // 1. IMAGE EDITING TEST
        // =====================================

        System.out.println("===== IMAGE EDITING TEST =====");

        OriginalMedia image = new OriginalMedia(
                Path.of("testFiles/photo.png"),
                "IMAGE"
        );

        Editor imageEditor = new Editor(image);

        imageEditor.executeCommand(
                new CropCommand(imageEditor, 10, 10, 200, 200)
        );

        imageEditor.executeCommand(
                new RotateCommand(imageEditor, 90)
        );

        imageEditor.executeCommand(
                new AddTextCommand(imageEditor, "Hello World", 50, 50)
        );

        imageEditor.executeCommand(
                new ApplyEffectCommand(imageEditor, "grayscale")
        );

        System.out.println("\nUndoing last operation...");
        imageEditor.undo();

        System.out.println("\nRedoing operation...");
        imageEditor.redo();

        renderer.render(
                imageEditor.getCurrentMedia(),
                "testFiles/edited_photo.png"
        );

        System.out.println("\nImage Editing History:");
        imageEditor.getHistory().getHistoryLog()
                .forEach(System.out::println);


        // =====================================
        // 2. AUDIO EDITING TEST
        // =====================================

        System.out.println("\n===== AUDIO EDITING TEST =====");

        OriginalMedia audio = new OriginalMedia(
                Path.of("testFiles/song.wav"),
                "AUDIO"
        );

        Editor audioEditor = new Editor(audio);

        audioEditor.executeCommand(
                new VolumeCommand(audioEditor, 0.5)
        );

        renderer.render(
                audioEditor.getCurrentMedia(),
                "testFiles/edited_audio.wav"
        );


        // =====================================
        // 3. VIDEO EDITING TEST
        // =====================================

        System.out.println("\n===== VIDEO EDITING TEST =====");

        OriginalMedia video = new OriginalMedia(
                Path.of("testFiles/movie.mp4"),
                "VIDEO"
        );

        VideoEditDecorator editedVideo =
                new VideoEditDecorator(video, "Trim video");

        editedVideo = new VideoEditDecorator(
                editedVideo,
                "Rotate video 90 degrees"
        );

        editedVideo = new VideoEditDecorator(
                editedVideo,
                "Add text overlay"
        );

        renderer.render(
                editedVideo,
                "testFiles/video_report.txt"
        );


        // =====================================
        // 4. ORIGINAL MEDIA PRESERVATION TEST
        // =====================================

        System.out.println("\n===== ORIGINAL MEDIA TEST =====");

        System.out.println(
                "Original image path: " + image.getOriginalPath()
        );

        System.out.println(
                "Original audio path: " + audio.getOriginalPath()
        );

        System.out.println(
                "Original video path: " + video.getOriginalPath()
        );

        System.out.println("\nAll editing tests completed.");
    }
}
