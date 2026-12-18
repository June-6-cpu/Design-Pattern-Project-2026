package com.digitalmedia.workspace;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.User;
import com.digitalmedia.security.PermissionAction;
import com.digitalmedia.security.PermissionManager;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.security.PermissionService;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import com.digitalmedia.assets.Asset;
import com.digitalmedia.importers.ImporterRegistry;

public class ProjectWorkspace {

    private final Map<String, Project> projects;
    private final PermissionService permissionManager;
    private final Map<String, List<ProjectVersion>> versions;

    public ProjectWorkspace() {
        this(new PermissionManager());
    }

    public ProjectWorkspace(PermissionService permissionManager) {
        if (permissionManager == null) {
            throw new IllegalArgumentException(
                    "Permission service cannot be null."
            );
        }

        this.projects = new LinkedHashMap<>();
        this.permissionManager = permissionManager;
        this.versions = new LinkedHashMap<>();
    }

    // Create a new project
    public Project createProject(
            User owner, String name, String description) {

        permissionManager.requirePermission(
                owner, null, PermissionAction.CREATE_PROJECT);

        Project project = new Project(name, description, owner);
        projects.put(project.getId(), project);

        return project;
    }

    // Retrieve a project if the user has permission to view it
    public Project getProject(String projectId, User user) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.VIEW_PROJECT);

        return project;
    }

    // Update project details
    public void updateProject(
            String projectId, User user,
            String name, String description) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.EDIT_PROJECT);

        project.setName(name);
        project.setDescription(description);
    }

    // Delete a project
    public void deleteProject(String projectId, User user) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.DELETE_PROJECT);

        projects.remove(projectId);
        versions.remove(projectId);
    }

    // Assign a collaborator to a project
    public void assignUser(
            String projectId, User owner, User collaborator) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                owner, project, PermissionAction.ASSIGN_USERS);

        project.addCollaborator(collaborator);
    }

    // Remove a collaborator from a project
    public void removeUser(
            String projectId, User owner, User collaborator) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                owner, project, PermissionAction.ASSIGN_USERS);

        project.removeCollaborator(collaborator);
    }

    // Change project visibility
    public void changeVisibility(
            String projectId, User user,
            ProjectVisibility visibility) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.CHANGE_VISIBILITY);

        project.setVisibility(visibility);
    }

    // Get all projects stored in the workspace
    public Collection<Project> getAllProjects() {
        return List.copyOf(projects.values());
    }

    // Find a project by its ID
    private Project findProject(String projectId) {

        Project project = projects.get(projectId);

        if (project == null) {
            throw new NoSuchElementException(
                    "Project not found: " + projectId);
        }

        return project;
    }

    // Create a new project version
    public ProjectVersion createVersion(
            String projectId, User user) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.CREATE_VERSION);

        List<ProjectVersion> projectVersions =
                versions.computeIfAbsent(
                        projectId, id -> new java.util.ArrayList<>());

        int nextVersionNumber = projectVersions.size() + 1;

        ProjectVersion version = new ProjectVersion(
                nextVersionNumber, project, user);

        projectVersions.add(version);

        return version;
    }

    // Retrieve all saved versions of a project
    public List<ProjectVersion> getVersions(
            String projectId, User user) {

        Project project = getProject(projectId, user);

        return List.copyOf(
                versions.getOrDefault(project.getId(), List.of()));
    }

    // Retrieve the latest saved version
    public ProjectVersion getLatestVersion(
            String projectId, User user) {

        List<ProjectVersion> projectVersions =
                getVersions(projectId, user);

        if (projectVersions.isEmpty()) {
            return null;
        }

        return projectVersions.get(projectVersions.size() - 1);
    }

    // Import an asset and attach it to an existing project
    public Asset importAsset(
            String projectId, User user, String filePath) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.EDIT_PROJECT);

        Asset asset = ImporterRegistry
                .forFile(filePath)
                .importAsset(filePath);

        project.addAsset(asset);

        return asset;
    }

    public void removeAsset(
            String projectId, User user, Asset asset) {

        Project project = findProject(projectId);

        permissionManager.requirePermission(
                user, project, PermissionAction.EDIT_PROJECT);

        project.removeAsset(asset);
    }
}
