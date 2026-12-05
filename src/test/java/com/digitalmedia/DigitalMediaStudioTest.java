package com.digitalmedia;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.studio.DigitalMediaStudio;

public class DigitalMediaStudioTest {

    public static void main(String[] args) {

        DigitalMediaStudio studio = new DigitalMediaStudio();

        // Test 1: Register users
        User creator = studio.registerUser(
                "Sara", "sara@example.com", Role.CREATOR);

        User reviewer = studio.registerUser(
                "Mariam", "mariam@example.com", Role.REVIEWER);

        check(creator != null && reviewer != null,
                "Users can register through the studio.");

        // Test 2: Create a project using a registered account
        Project project = studio.createProject(
                creator.getId(),
                "My Studio Project",
                "Integration test project.");

        check(project != null,
                "Registered creator can create a project.");

        // Test 3: Assign a registered collaborator
        studio.assignCollaborator(
                project.getId(), creator.getId(), reviewer.getId());

        check(project.hasCollaborator(reviewer),
                "Registered reviewer can be assigned to a project.");

        // Test 4: Change project visibility
        studio.changeVisibility(
                project.getId(), creator.getId(),
                ProjectVisibility.TEAM_ONLY);

        check(project.getVisibility() == ProjectVisibility.TEAM_ONLY,
                "Project visibility can be changed through the studio.");

        // Test 5: Reviewer accesses the project
        check(studio.getProject(
                        project.getId(), reviewer.getId()) == project,
                "Assigned reviewer can access the project.");

        // Test 6: Create a project version
        ProjectVersion version = studio.createVersion(
                project.getId(), creator.getId());

        check(version.getVersionNumber() == 1,
                "Creator can create a project version through the studio.");

        // Test 7: Retrieve version history
        check(studio.getVersions(
                        project.getId(), reviewer.getId()).size() == 1,
                "Reviewer can retrieve authorized version history.");

        // Test 8: Reject an unregistered account
        expectNoSuchElementException(() ->
                        studio.createProject(
                                "unknown-id",
                                "Invalid Project",
                                "This should not be created."),
                "Unregistered user cannot create a project.");

        // Test 9: Reject unauthorized project editing
        expectSecurityException(() ->
                        studio.changeVisibility(
                                project.getId(), reviewer.getId(),
                                ProjectVisibility.PUBLIC),
                "Reviewer cannot change project visibility.");

        System.out.println("\nAll studio integration tests completed!");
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
        } catch (java.util.NoSuchElementException exception) {
            System.out.println("PASSED: " + message);
        }
    }
}
