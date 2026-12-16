package com.digitalmedia;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.workspace.ProjectWorkspace;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.ProjectVersion;
import java.util.NoSuchElementException;

public class WorkspaceTest {

    public static void main(String[] args) {

        ProjectWorkspace workspace = new ProjectWorkspace();

        // Create users with different roles
        User creator = new User(
                "Sara", "sara@example.com", Role.CREATOR);

        User reviewer = new User(
                "Mariam", "mariam@example.com", Role.REVIEWER);

        User outsider = new User(
                "Ahmed", "ahmed@example.com", Role.PUBLISHER);

        // Test 1: Creator creates a project
        Project project = workspace.createProject(
                creator,
                "My First Video",
                "A test project for the digital media studio."
        );

        check(project != null, "Creator can create a project.");

        // Test 2: Owner assigns a reviewer
        workspace.assignUser(
                project.getId(), creator, reviewer);

        check(project.hasCollaborator(reviewer),
                "Owner can assign a collaborator.");

        // Verify private projects are visible only to their owner
        expectSecurityException(() ->
                        workspace.getProject(project.getId(), reviewer),
                "Reviewer cannot view a private project."
        );

        // Make the project visible to its team
        workspace.changeVisibility(
                project.getId(),
                creator,
                ProjectVisibility.TEAM_ONLY
        );

        // Test 3: Assigned reviewer can view the project
        Project visibleProject = workspace.getProject(
                project.getId(), reviewer);

        check(visibleProject == project,
                "Assigned reviewer can view the project.");

        // Test 4: Reviewer cannot edit the project
        expectSecurityException(() ->
                        workspace.updateProject(
                                project.getId(),
                                reviewer,
                                "Changed Name",
                                "Unauthorized edit."
                        ),
                "Reviewer cannot edit the project."
        );

        // Test 5: Reviewer cannot delete the project
        expectSecurityException(() ->
                        workspace.deleteProject(
                                project.getId(), reviewer),
                "Reviewer cannot delete the project."
        );

        // Test 6: Outsider cannot view a team-only project
        expectSecurityException(() ->
                        workspace.getProject(
                                project.getId(), outsider),
                "Outsider cannot view a team-only project."
        );

        // Test 7: Creator can still access the project
        check(workspace.getProject(
                        project.getId(), creator) == project,
                "Project owner can access their project.");

        System.out.println("\nAll workspace tests completed!");


        // Test 8: Owner creates the first version
        ProjectVersion version1 = workspace.createVersion(
                project.getId(), creator);

        check(version1.getVersionNumber() == 1,
                "First version is numbered 1.");

        check(version1.getProjectName().equals("My First Video"),
                "First version stores the original project name.");

        // Test 9: Update project and create another version
        workspace.updateProject(
                project.getId(),
                creator,
                "Updated Video",
                "Updated project description."
        );

        ProjectVersion version2 = workspace.createVersion(
                project.getId(), creator);

        check(version2.getVersionNumber() == 2,
                "Second version is numbered 2.");

        // Test 10: Old version remains unchanged
        check(version1.getProjectName().equals("My First Video"),
                "Previous version remains unchanged.");

        // Test 11: Latest version contains updated information
        check(workspace.getLatestVersion(
                                project.getId(), creator).getProjectName()
                        .equals("Updated Video"),
                "Latest version contains updated project details.");

        // Test 12: Retrieve version history
        check(workspace.getVersions(
                        project.getId(), reviewer).size() == 2,
                "Authorized reviewer can view version history.");

        // Test 13: Reviewer cannot create versions
        expectSecurityException(() ->
                        workspace.createVersion(project.getId(), reviewer),
                "Reviewer cannot create project versions."
        );

        // Test 14: Owner removes a collaborator
        workspace.removeUser(
                project.getId(), creator, reviewer);

        check(!project.hasCollaborator(reviewer),
                "Owner can remove a collaborator.");

        // Test 15: Removed collaborator loses access
        expectSecurityException(() ->
                        workspace.getProject(project.getId(), reviewer),
                "Removed collaborator cannot access a team-only project.");

        // Test 16: Owner deletes the project
        workspace.deleteProject(project.getId(), creator);

        expectNoSuchElementException(() ->
                        workspace.getProject(project.getId(), creator),
                "Deleted project can no longer be retrieved.");

        expectNoSuchElementException(() ->
                        workspace.getVersions(project.getId(), creator),
                "Deleted project's version history is no longer accessible.");
    }

    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }

        System.out.println("PASSED: " + message);
    }

    private static void expectSecurityException(
            Runnable action, String message) {

        try {
            action.run();
            throw new AssertionError("FAILED: " + message);
        } catch (SecurityException exception) {
            System.out.println("PASSED: " + message);
        }
    }

    private static void expectNoSuchElementException(
            Runnable action, String message) {

        try {
            action.run();
            throw new AssertionError("FAILED: " + message);
        } catch (NoSuchElementException exception) {
            System.out.println("PASSED: " + message);
        }
    }
}
