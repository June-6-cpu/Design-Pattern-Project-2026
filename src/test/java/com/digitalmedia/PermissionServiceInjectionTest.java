package com.digitalmedia;

import com.digitalmedia.model.Project;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.security.PermissionAction;
import com.digitalmedia.security.PermissionService;
import com.digitalmedia.model.ProjectResource;
import com.digitalmedia.model.UserAccount;
import com.digitalmedia.workspace.ProjectWorkspace;

public class PermissionServiceInjectionTest {

    private static class TestPermissionService implements PermissionService {

        private PermissionAction lastAction;

        @Override
        public boolean hasPermission(
                UserAccount user,
                ProjectResource project,
                PermissionAction action) {
            lastAction = action;
            return true;
        }

        @Override
        public void requirePermission(
                UserAccount user,
                ProjectResource project,
                PermissionAction action) {
            lastAction = action;
        }
    }

    public static void main(String[] args) {

        TestPermissionService testService = new TestPermissionService();
        ProjectWorkspace workspace = new ProjectWorkspace(testService);

        User creator = new User(
                "Test Creator",
                "creator@example.com",
                Role.CREATOR
        );

        Project project = workspace.createProject(
                creator,
                "Test Project",
                "Testing permission service injection"
        );

        if (project == null) {
            throw new AssertionError("Project was not created.");
        }

        if (testService.lastAction != PermissionAction.CREATE_PROJECT) {
            throw new AssertionError(
                    "Workspace did not use the injected permission service."
            );
        }

        System.out.println("PASSED: Injected PermissionService was used.");

        boolean nullRejected = false;

        try {
            new ProjectWorkspace(null);
        } catch (IllegalArgumentException e) {
            nullRejected = true;
        }

        if (!nullRejected) {
            throw new AssertionError(
                    "Workspace should reject a null PermissionService."
            );
        }

        System.out.println("PASSED: Null PermissionService was rejected.");
        System.out.println("\nAll PermissionService injection tests passed!");
    }
}
