package com.digitalmedia;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.workspace.ProjectWorkspace;
import com.digitalmedia.model.ProjectVisibility;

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
}
