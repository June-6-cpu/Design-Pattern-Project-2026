package assets;

import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TextAsset extends BaseAsset {
    private long fileSize;
    private int lineCount;

    public TextAsset(String filePath) {
        super(filePath);
    }

    @Override
    public String getFileType() {
        return "Text";
    }

    @Override
    public boolean validate() {
        File file = new File(filePath);

        return file.exists() &&
                file.isFile() &&
                (fileName.toLowerCase().endsWith(".txt"));
    }

    @Override
    public String extractMetadata() {
        File file = new File(filePath);

        if (!validate()) {
            return "Invalid text file";
        }

        fileSize = file.length();
        lineCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            while (reader.readLine() != null) {
                lineCount++;
            }

            return "File Size: " + fileSize +
                    " bytes, Lines: " + lineCount;

        } catch (IOException e) {
            return "Could not extract text metadata";
        }
    }

    @Override
    public String generatePreview() {
        if (!validate()) {
            return "Cannot generate preview: Invalid text file";
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            StringBuilder preview = new StringBuilder();
            String line;
            int count = 0;

            while ((line = reader.readLine()) != null && count < 5) {
                preview.append(line).append("\n");
                count++;
            }

            return preview.toString();

        } catch (IOException e) {
            return "Could not generate preview";
        }
    }
}
