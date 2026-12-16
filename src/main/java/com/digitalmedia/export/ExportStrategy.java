//the interface
package com.digitalmedia.export;

public interface ExportStrategy {
    String getPresetName();
    ExportSettings getSettings();
    ExportSummary export(ExportableProject project);
}