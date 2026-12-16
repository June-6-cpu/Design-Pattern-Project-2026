package com.digitalmedia.export;

public class ArchiveExportStrategy implements ExportStrategy {

    private static final ExportSettings SETTINGS =
            new ExportSettings("MOV", "original resolution", "minimal");
    private static final double SIZE_FACTOR = 1.0;

    @Override public String getPresetName() { return "ARCHIVE"; }

    @Override public ExportSettings getSettings() { return SETTINGS; }

    @Override
    public ExportSummary export(ExportableProject project) {
        String fileName = project.getName().replace(' ', '_') + "_archive.mov";
        double size = project.getSourceSizeMb() * SIZE_FACTOR;
        return new ExportSummary(getPresetName(), fileName, SETTINGS,
                size, project.getDurationSeconds());
    }
}