package com.digitalmedia.studio;

import com.digitalmedia.account.UserManager;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.workspace.ProjectWorkspace;

import java.util.List;

public class DigitalMediaStudio {

    private final UserManager userManager;
    private final ProjectWorkspace projectWorkspace;

    public DigitalMediaStudio() {
        this.userManager = new UserManager();
        this.projectWorkspace = new ProjectWorkspace();
    }

    // Register a user in the studio
    public User registerUser(
            String name, String email, Role role) {

        return userManager.registerUser(name, email, role);
    }

    // Create a project using a registered user as its owner
    public Project createProject(
            String ownerId, String name, String description) {

        User owner = userManager.getUserById(ownerId);

        return projectWorkspace.createProject(
                owner, name, description);
    }

    // Update an existing project
    public void updateProject(
            String projectId,
            String userId,
            String name,
            String description) {

        User user = userManager.getUserById(userId);

        projectWorkspace.updateProject(
                projectId, user, name, description);
    }

    // Delete an existing project
    public void deleteProject(
            String projectId,
            String userId) {

        User user = userManager.getUserById(userId);

        projectWorkspace.deleteProject(projectId, user);
    }

    // Assign a registered user to an existing project
    public void assignCollaborator(
            String projectId, String ownerId,
            String collaboratorId) {

        User owner = userManager.getUserById(ownerId);
        User collaborator =
                userManager.getUserById(collaboratorId);

        projectWorkspace.assignUser(
                projectId, owner, collaborator);
    }

    // Remove a collaborator from an existing project
    public void removeCollaborator(
            String projectId,
            String ownerId,
            String collaboratorId) {

        User owner = userManager.getUserById(ownerId);
        User collaborator = userManager.getUserById(collaboratorId);

        projectWorkspace.removeUser(
                projectId, owner, collaborator);
    }

    // Retrieve a project using the requesting user's account
    public Project getProject(
            String projectId, String userId) {

        User user = userManager.getUserById(userId);

        return projectWorkspace.getProject(projectId, user);
    }

    // Change project visibility
    public void changeVisibility(
            String projectId, String userId,
            ProjectVisibility visibility) {

        User user = userManager.getUserById(userId);

        projectWorkspace.changeVisibility(
                projectId, user, visibility);
    }

    // Create a new project version
    public ProjectVersion createVersion(
            String projectId, String userId) {

        User user = userManager.getUserById(userId);

        return projectWorkspace.createVersion(
                projectId, user);
    }

    // Retrieve project version history
    public List<ProjectVersion> getVersions(
            String projectId, String userId) {

        User user = userManager.getUserById(userId);

        return projectWorkspace.getVersions(
                projectId, user);
    }
}
