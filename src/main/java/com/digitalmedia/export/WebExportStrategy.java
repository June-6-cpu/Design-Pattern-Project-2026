package com.digitalmedia.export;

public class WebExportStrategy implements ExportStrategy {

    private static final ExportSettings SETTINGS =
            new ExportSettings("MP4", "720p", "optimized for size");
    private static final double SIZE_FACTOR = 0.12;

    @Override public String getPresetName() { return "WEB"; }

    @Override public ExportSettings getSettings() { return SETTINGS; }

    @Override
    public ExportSummary export(ExportableProject project) {
        String fileName = project.getName().replace(' ', '_') + "_web.mp4";
        double size = project.getSourceSizeMb() * SIZE_FACTOR;
        return new ExportSummary(getPresetName(), fileName, SETTINGS,
                size, project.getDurationSeconds());
    }
}