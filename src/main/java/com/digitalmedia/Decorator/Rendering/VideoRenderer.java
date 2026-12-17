package com.digitalmedia.Decorator.Rendering;

import com.digitalmedia.Decorator.*;
import com.digitalmedia.Decorator.OperationInterfaces.VideoOperation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VideoRenderer {

    public String render(MediaComponent media) throws IOException {

        if (!media.getMediaType().equals("VIDEO")) {
            throw new IllegalArgumentException(
                    "VideoRenderer only supports videos."
            );
        }

        Path original = media.getOriginalPath();

        if (!Files.exists(original)) {
            throw new IOException("Original video file not found.");
        }

        StringBuilder report = new StringBuilder();

        report.append("VIDEO RENDERING REPORT\n");
        report.append("======================\n");

        report.append("Original file: ")
                .append(original.getFileName())
                .append("\n\n");

        report.append("Editing operations:\n");

        int count = 1;

        for (MediaOperation operation : media.getOperations()) {

            if (!(operation instanceof VideoOperation)) {
                throw new IllegalArgumentException(
                        "Invalid operation for video: "
                                + operation.getDescription()
                );
            }

            report.append(count++)
                    .append(". ")
                    .append(operation.getDescription())
                    .append("\n");
        }

        if (count == 1) {
            report.append("No operations applied.\n");
        }

        report.append("\nSimulated rendering completed.");

        return report.toString();
    }

    public void export(
            String renderedResult,
            String outputPath
    ) throws IOException {

        Path path = Path.of(outputPath);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        Files.writeString(path, renderedResult);

        System.out.println(
                "Video rendering report saved to: " + path
        );
    }

    public void renderAndExport(
            MediaComponent media,
            String outputPath
    ) throws IOException {

        String result = render(media);

        export(result, outputPath);
    }
}
