package com.digitalmedia;

import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.studio.DigitalMediaStudio;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.Role;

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

        // Create a project version
        ProjectVersion version = studio.createVersion(
                project.getId(),
                creator.getId()
        );

        if (version.getVersionNumber() != 1) {
            throw new AssertionError("Version creation failed.");
        }

        // Retrieve version history
        List<ProjectVersion> versions = studio.getVersions(
                project.getId(),
                creator.getId()
        );

        if (versions.size() != 1) {
            throw new AssertionError("Version history retrieval failed.");
        }

        System.out.println("PASSED: Project version created through Facade.");
        System.out.println("PASSED: Version history retrieved through Facade.");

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