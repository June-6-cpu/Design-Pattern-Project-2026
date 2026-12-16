package com.digitalmedia.export;

public class SocialExportStrategy implements ExportStrategy {

    private static final ExportSettings SETTINGS =
            new ExportSettings("MP4", "1080p", "compressed");
    private static final double SIZE_FACTOR = 0.30;

    @Override public String getPresetName() { return "SOCIAL"; }

    @Override public ExportSettings getSettings() { return SETTINGS; }

    @Override
    public ExportSummary export(ExportableProject project) {
        String fileName = project.getName().replace(' ', '_') + "_social.mp4";
        double size = project.getSourceSizeMb() * SIZE_FACTOR;
        return new ExportSummary(getPresetName(), fileName, SETTINGS,
                size, project.getDurationSeconds());
    }
}