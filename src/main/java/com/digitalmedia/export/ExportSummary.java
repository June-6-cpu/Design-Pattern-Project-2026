package com.digitalmedia.export;

public record ExportSummary(String preset,
                            String fileName,
                            ExportSettings settings,
                            double sizeMb,
                            int durationSeconds) {

    @Override
    public String toString() {
        return String.format("%s -> %s [%s, %s, %s compression] %.1f MB, %ds",
                preset, fileName,
                settings.format(), settings.resolution(), settings.compression(),
                sizeMb, durationSeconds);
    }
}