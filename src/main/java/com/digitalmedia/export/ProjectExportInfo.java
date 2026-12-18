//bridging between project information (size,length, etc) & export
package com.digitalmedia.export;

import com.digitalmedia.model.ProjectResource;

public class ProjectExportInfo implements ExportableProject {

    private final ProjectResource project;
    private final int durationSeconds;
    private final double sourceSizeMb;

    public ProjectExportInfo(ProjectResource project, int durationSeconds, double sourceSizeMb) {
        if (project == null)
            throw new IllegalArgumentException("A project is required");
        if (durationSeconds <= 0 || sourceSizeMb <= 0)
            throw new IllegalArgumentException("Duration and size must be positive");
        this.project = project;
        this.durationSeconds = durationSeconds;
        this.sourceSizeMb = sourceSizeMb;
    }

    public ProjectResource getProject() { return project; }
    @Override public String getName() { return project.getName(); }
    @Override public int getDurationSeconds() { return durationSeconds; }
    @Override public double getSourceSizeMb() { return sourceSizeMb; }
}