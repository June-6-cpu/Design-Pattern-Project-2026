package com.digitalmedia;

import com.digitalmedia.studio.DigitalMediaStudio;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.Role;

import java.util.List;

public class FacadeTest {

    public static void main(String[] args) {

        // Create the Facade
        DigitalMediaStudio studio = new DigitalMediaStudio();

        // Register a creator through the Facade
        var creator = studio.registerUser(
                "Sara",
                "sara@example.com",
                Role.CREATOR
        );

        // Create a project through the Facade
        Project project = studio.createProject(
                creator.getId(),
                "Travel Video",
                "My first editing project"
        );

        if (!project.getName().equals("Travel Video")) {
            throw new AssertionError("Project creation failed.");
        }

        System.out.println("PASSED: Creator registered through Facade.");
        System.out.println("PASSED: Project created through Facade.");

        // Create a project version through the Facade
        ProjectVersion version = studio.createVersion(
                project.getId(),
                creator.getId()
        );

        if (version.getVersionNumber() != 1) {
            throw new AssertionError("Version creation failed.");
        }

        // Retrieve version history through the Facade
        List<ProjectVersion> versions = studio.getVersions(
                project.getId(),
                creator.getId()
        );

        if (versions.size() != 1) {
            throw new AssertionError("Version history retrieval failed.");
        }

        System.out.println("PASSED: Project version created through Facade.");
        System.out.println("PASSED: Version history retrieved through Facade.");

        System.out.println("\nAll Facade tests completed!");
    }
}
