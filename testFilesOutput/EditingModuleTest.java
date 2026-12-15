
import java.nio.file.Path;
import Decorator.MediaComponent;
import Decorator.Rendering.MediaRenderer;
import Decorator.OriginalMedia;
import Command.Editor;
import Command.CropCommand;
import Command.RotateCommand;
import Command.AddTextCommand;
import Command.VolumeCommand;
import Decorator.Decorators.VideoEditDecorator;
import Command.ApplyEffectCommand;

import java.nio.file.Files;

public class EditingModuleTest {

    public static void main(String[] args) {

        try {
                    // Print the folder from which Java is running
        System.out.println("Working directory: "
                + System.getProperty("user.dir"));
                Path folder = Path.of("Design-Pattern-Project-2026/testFiles");

            System.out.println("\nDoes testFiles folder exist? "
                    + Files.exists(folder));

            if (Files.exists(folder)) {
                System.out.println("\nFiles inside testFiles:");

                try (var files = Files.list(folder)) {
                    files.forEach(System.out::println);
                }
            }

            // ==========================================
            // 1. IMAGE EDITING TEST
            // ==========================================

            System.out.println("========== IMAGE EDITING TEST ==========");

            // Replace this with the actual location of your image.
            Path imagePath = Path.of("Design-Pattern-Project-2026/testFiles/photo.png");

            // Check whether the image exists before rendering.
            System.out.println("Image path: " + imagePath.toAbsolutePath());

            if (!Files.isRegularFile(imagePath)) {
                throw new IllegalArgumentException(
                    "Image file was not found. Check this path: "
                    + imagePath.toAbsolutePath()
                );
            }

            // Create the original image.
            MediaComponent image = new OriginalMedia(imagePath, "IMAGE");

            // Create an editor.
            Editor imageEditor = new Editor(image);

            // Apply editing commands.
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

            // Undo the last operation.
            System.out.println("\nUndoing last image operation...");
            imageEditor.undo();

            // Redo the operation.
            System.out.println("Redoing image operation...");
            imageEditor.redo();

            // Render and export the edited image.
            MediaRenderer renderer = new MediaRenderer();

            renderer.render(
                imageEditor.getCurrentMedia(),
                "Design-Pattern-Project-2026/testFilesOutput/edited_photo.png"
            );

            System.out.println("Edited image exported successfully.");

            // Display image editing history.
            System.out.println("\nIMAGE EDITING HISTORY:");

            for (String entry : imageEditor.getHistory().getHistoryLog()) {
                System.out.println(entry);
            }


            // ==========================================
            // 2. AUDIO EDITING TEST
            // ==========================================

            System.out.println("\n========== AUDIO EDITING TEST ==========");

            // Replace this with the actual location of your audio file.
            Path audioPath = Path.of("Design-Pattern-Project-2026/testFiles/song.wav");

            if (!Files.isRegularFile(audioPath)) {
                throw new IllegalArgumentException(
                    "Audio file was not found: "
                    + audioPath.toAbsolutePath()
                );
            }

            MediaComponent audio = new OriginalMedia(audioPath, "AUDIO");

            Editor audioEditor = new Editor(audio);

            // Reduce audio volume to 50%.
            audioEditor.executeCommand(
                new VolumeCommand(audioEditor, 0.1)
            );

            // Export edited audio.
            renderer.render(
                audioEditor.getCurrentMedia(),
                "Design-Pattern-Project-2026/testFilesOutput/edited_audio.wav"
            );

            System.out.println("Edited audio exported successfully.");


            // ==========================================
            // 3. VIDEO EDITING TEST
            // ==========================================

            System.out.println("\n========== VIDEO EDITING TEST ==========");

            // Replace this with the actual location of your video file.
            Path videoPath = Path.of("Design-Pattern-Project-2026/testFiles/movie.mp4");

            if (!Files.isRegularFile(videoPath)) {
                throw new IllegalArgumentException(
                    "Video file was not found: "
                    + videoPath.toAbsolutePath()
                );
            }

            MediaComponent video = new OriginalMedia(videoPath, "VIDEO");

            // Apply simulated video operations.
            video = new VideoEditDecorator(video, "Trim video");
            video = new VideoEditDecorator(video, "Rotate video 90 degrees");
            video = new VideoEditDecorator(video, "Add text overlay");

            // Export the video editing report.
            renderer.render(
                video,
                "Design-Pattern-Project-2026/testFilesOutput/video_report.txt"
            );

            System.out.println("Video editing report exported successfully.");


            // ==========================================
            // 4. FINAL RESULT
            // ==========================================

            System.out.println("\n========== TESTING COMPLETED ==========");
            System.out.println("All editing tests completed successfully.");

        } catch (Exception e) {

            System.out.println("\nAn error occurred during testing:");
            e.printStackTrace();

        }
    }
}

