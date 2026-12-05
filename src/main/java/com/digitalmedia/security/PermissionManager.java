package com.digitalmedia.security;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;

public class PermissionManager {

    public boolean hasPermission(
            User user,
            Project project,
            PermissionAction action) {

        if (user == null || action == null) {
            return false;
        }

        // Creating projects is restricted to creators.
        if (action == PermissionAction.CREATE_PROJECT) {
            return user.getRole() == Role.CREATOR;
        }

        if (project == null) {
            return false;
        }

        boolean isOwner = project.getOwner().getId().equals(user.getId());
        boolean isCollaborator = project.getCollaborators()
                .stream()
                .anyMatch(collaborator ->
                        collaborator.getId().equals(user.getId()));

        boolean canView =
                project.getVisibility() == ProjectVisibility.PUBLIC
                        || isOwner
                        || (project.getVisibility() == ProjectVisibility.TEAM_ONLY
                        && isCollaborator);

        // Viewing depends on project visibility and membership.
        if (action == PermissionAction.VIEW_PROJECT) {
            return canView;
        }

        // Only creators can perform project management operations.
        if (user.getRole() != Role.CREATOR) {
            return false;
        }

        // Editing and creating versions are allowed for
        // the owner and assigned creator collaborators.
        if (action == PermissionAction.EDIT_PROJECT
                || action == PermissionAction.CREATE_VERSION) {
            return isOwner || isCollaborator;
        }

        // These operations are restricted to the project owner.
        if (action == PermissionAction.DELETE_PROJECT
                || action == PermissionAction.ASSIGN_USERS
                || action == PermissionAction.CHANGE_VISIBILITY) {
            return isOwner;
        }

        return false;
    }

    public void requirePermission(
            User user,
            Project project,
            PermissionAction action) {

        if (!hasPermission(user, project, action)) {
            throw new SecurityException(
                    "You do not have permission to perform: " + action
            );
        }
    }
}
