package com.digitalmedia.model;

import java.time.LocalDateTime;
import java.util.Set;

public class ProjectVersion {

    private final int versionNumber;
    private final String projectId;
    private final String projectName;
    private final String description;
    private final ProjectVisibility visibility;
    private final Set<String> collaboratorIds;
    private final String createdBy;
    private final LocalDateTime createdAt;

    public ProjectVersion(int versionNumber, Project project, User creator) {

        if (versionNumber <= 0) {
            throw new IllegalArgumentException(
                    "Version number must be positive.");
        }

        if (project == null || creator == null) {
            throw new IllegalArgumentException(
                    "Project and creator cannot be null.");
        }

        this.versionNumber = versionNumber;
        this.projectId = project.getId();
        this.projectName = project.getName();
        this.description = project.getDescription();
        this.visibility = project.getVisibility();

        this.collaboratorIds = project.getCollaborators()
                .stream()
                .map(User::getId)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());

        this.createdBy = creator.getId();
        this.createdAt = LocalDateTime.now();
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getDescription() {
        return description;
    }

    public ProjectVisibility getVisibility() {
        return visibility;
    }

    public Set<String> getCollaboratorIds() {
        return collaboratorIds;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
