package com.digitalmedia.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ExportPackageWriter {

    private ExportPackageWriter() {}

    public static void write(Path target, String manifest, Map<String, Path> files)
            throws IOException {
        try (OutputStream out = Files.newOutputStream(target);
             ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8)) {

            zip.putNextEntry(new ZipEntry("manifest.txt"));
            zip.write(manifest.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();

            for (Map.Entry<String, Path> file : files.entrySet()) {
                zip.putNextEntry(new ZipEntry(file.getKey().replace('\\', '/')));
                Files.copy(file.getValue(), zip);
                zip.closeEntry();
            }
        }
    }
}
