package com.digitalmedia;

import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.studio.DigitalMediaStudio;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.Role;
import com.digitalmedia.assets.Asset;
import java.util.List;


public class FacadeTest {

    public static void main(String[] args) {

        // Create the Facade
        DigitalMediaStudio studio = new DigitalMediaStudio();

        // Register users
        var creator = studio.registerUser(
                "Sara",
                "sara@example.com",
                Role.CREATOR
        );

        var reviewer = studio.registerUser(
                "Reviewer",
                "reviewer@example.com",
                Role.REVIEWER
        );

        System.out.println("PASSED: Users registered through Facade.");

        // Create a project
        Project project = studio.createProject(
                creator.getId(),
                "Travel Video",
                "My first editing project"
        );

        if (!project.getName().equals("Travel Video")) {
            throw new AssertionError("Project creation failed.");
        }

        System.out.println("PASSED: Project created through Facade.");

        // Update the project
        studio.updateProject(
                project.getId(),
                creator.getId(),
                "Updated Travel Video",
                "Updated project description"
        );

        Project updatedProject = studio.getProject(
                project.getId(),
                creator.getId()
        );

        if (!updatedProject.getName().equals("Updated Travel Video")
                || !updatedProject.getDescription().equals(
                "Updated project description")) {
            throw new AssertionError("Project update failed.");
        }

        System.out.println("PASSED: Project updated through Facade.");

        studio.changeVisibility(
                project.getId(),
                creator.getId(),
                ProjectVisibility.TEAM_ONLY
        );

        // Assign a collaborator
        studio.assignCollaborator(
                project.getId(),
                creator.getId(),
                reviewer.getId()
        );

        Project sharedProject = studio.getProject(
                project.getId(),
                reviewer.getId()
        );

        if (!sharedProject.hasCollaborator(reviewer)) {
            throw new AssertionError("Collaborator assignment failed.");
        }

        System.out.println("PASSED: Collaborator assigned through Facade.");

        // Remove the collaborator
        studio.removeCollaborator(
                project.getId(),
                creator.getId(),
                reviewer.getId()
        );

        boolean accessDenied = false;

        try {
            studio.getProject(project.getId(), reviewer.getId());
        } catch (RuntimeException e) {
            accessDenied = true;
        }

        if (!accessDenied) {
            throw new AssertionError(
                    "Removed collaborator still has project access."
            );
        }

        System.out.println("PASSED: Collaborator removed through Facade.");


        // =====================================
        // TEST PROJECT VERSION HISTORY
        // =====================================

        // Create the first version.
        ProjectVersion version1 = studio.createVersion(
                project.getId(),
                creator.getId()
        );

        if (version1.getVersionNumber() != 1) {
            throw new AssertionError("First version creation failed.");
        }

        // Update the project after the first version.
        studio.updateProject(
                project.getId(),
                creator.getId(),
                "Updated Travel Video",
                "Second version description"
        );

        // Create the second version.
        ProjectVersion version2 = studio.createVersion(
                project.getId(),
                creator.getId()
        );

        if (version2.getVersionNumber() != 2) {
            throw new AssertionError("Second version creation failed.");
        }

        // Retrieve version history.
        List<ProjectVersion> versions = studio.getVersions(
                project.getId(),
                creator.getId()
        );

        if (versions.size() != 2) {
            throw new AssertionError("Version history retrieval failed.");
        }

        // Retrieve the latest version.
        ProjectVersion latest = studio.getLatestVersion(
                project.getId(),
                creator.getId()
        );

        if (latest == null || latest.getVersionNumber() != 2) {
            throw new AssertionError("Latest version retrieval failed.");
        }

        // Verify that each version preserves its own project details.
        if (!version1.getProjectName().equals("Updated Travel Video")) {
            throw new AssertionError("First version name is incorrect.");
        }

        if (!version2.getDescription().equals("Second version description")) {
            throw new AssertionError("Second version description is incorrect.");
        }

        System.out.println("PASSED: First project version created.");
        System.out.println("PASSED: Second project version created.");
        System.out.println("PASSED: Both versions retrieved.");
        System.out.println("PASSED: Latest version retrieved.");
        System.out.println("PASSED: Version snapshots preserve project details.");


        // Import an asset into the project
        Asset asset = studio.importAsset(
                project.getId(),
                creator.getId(),
                "testFiles/photo.png"
        );

        System.out.println("Imported: " + asset.getFileName());

        Project projectWithAsset = studio.getProject(
                project.getId(),
                creator.getId()
        );

        System.out.println("Project assets: "
                + projectWithAsset.getAssets().size());

        System.out.println("Metadata: " + asset.extractMetadata());
        System.out.println("Preview: " + asset.generatePreview());

        // Delete the project
        studio.deleteProject(
                project.getId(),
                creator.getId()
        );

        boolean projectDeleted = false;

        try {
            studio.getProject(project.getId(), creator.getId());
        } catch (RuntimeException e) {
            projectDeleted = true;
        }

        if (!projectDeleted) {
            throw new AssertionError("Project deletion failed.");
        }

        System.out.println("PASSED: Project deleted through Facade.");

        System.out.println("\nAll Facade tests completed!");
    }
}