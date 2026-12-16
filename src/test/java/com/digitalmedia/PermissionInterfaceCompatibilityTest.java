package com.digitalmedia;

import com.digitalmedia.model.*;
import com.digitalmedia.security.*;

import java.util.Set;

public class PermissionInterfaceCompatibilityTest {

    // A different implementation of UserAccount.
    private record TestUser(
            String id,
            String name,
            String email,
            Role role
    ) implements UserAccount {

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getEmail() {
            return email;
        }

        @Override
        public Role getRole() {
            return role;
        }
    }

    // A different implementation of ProjectResource.
    private static class TestProject implements ProjectResource {

        private final UserAccount owner;
        private final Set<UserAccount> collaborators;
        private final ProjectVisibility visibility;

        TestProject(
                UserAccount owner,
                Set<UserAccount> collaborators,
                ProjectVisibility visibility) {
            this.owner = owner;
            this.collaborators = collaborators;
            this.visibility = visibility;
        }

        @Override
        public String getId() {
            return "test-project";
        }

        @Override
        public String getName() {
            return "Test Project";
        }

        @Override
        public String getDescription() {
            return "Interface compatibility test";
        }

        @Override
        public UserAccount getOwner() {
            return owner;
        }

        @Override
        public Set<? extends UserAccount> getCollaborators() {
            return collaborators;
        }

        @Override
        public ProjectVisibility getVisibility() {
            return visibility;
        }
    }

    private static int checks = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }

        checks++;
        System.out.println("PASSED: " + message);
    }

    public static void main(String[] args) {

        PermissionManager manager = new PermissionManager();

        TestUser creator = new TestUser(
                "1", "Creator", "creator@test.com", Role.CREATOR
        );

        TestUser collaborator = new TestUser(
                "2", "Collaborator", "collaborator@test.com", Role.CREATOR
        );

        TestUser reviewer = new TestUser(
                "3", "Reviewer", "reviewer@test.com", Role.REVIEWER
        );

        TestUser outsider = new TestUser(
                "4", "Outsider", "outsider@test.com", Role.PUBLISHER
        );

        TestProject teamProject = new TestProject(
                creator,
                Set.of(collaborator),
                ProjectVisibility.TEAM_ONLY
        );

        TestProject privateProject = new TestProject(
                creator,
                Set.of(),
                ProjectVisibility.PRIVATE
        );

        TestProject publicProject = new TestProject(
                creator,
                Set.of(),
                ProjectVisibility.PUBLIC
        );

        // Project creation.
        check(
                manager.hasPermission(
                        creator, null, PermissionAction.CREATE_PROJECT
                ),
                "Interface-based creator can create projects."
        );

        check(
                !manager.hasPermission(
                        reviewer, null, PermissionAction.CREATE_PROJECT
                ),
                "Interface-based reviewer cannot create projects."
        );

        // Viewing permissions.
        check(
                manager.hasPermission(
                        reviewer, publicProject, PermissionAction.VIEW_PROJECT
                ),
                "Anyone can view a public project."
        );

        check(
                manager.hasPermission(
                        collaborator, teamProject, PermissionAction.VIEW_PROJECT
                ),
                "Collaborator can view a team-only project."
        );

        check(
                !manager.hasPermission(
                        reviewer, teamProject, PermissionAction.VIEW_PROJECT
                ),
                "Non-collaborator cannot view a team-only project."
        );

        check(
                !manager.hasPermission(
                        reviewer, privateProject, PermissionAction.VIEW_PROJECT
                ),
                "Reviewer cannot view another user's private project."
        );

        // Editing and version permissions.
        check(
                manager.hasPermission(
                        collaborator, teamProject, PermissionAction.EDIT_PROJECT
                ),
                "Creator collaborator can edit a team-only project."
        );

        check(
                manager.hasPermission(
                        collaborator, teamProject, PermissionAction.CREATE_VERSION
                ),
                "Creator collaborator can create a project version."
        );

        check(
                !manager.hasPermission(
                        reviewer, teamProject, PermissionAction.EDIT_PROJECT
                ),
                "Reviewer cannot edit a project."
        );

        // Owner-only operations.
        check(
                manager.hasPermission(
                        creator, teamProject, PermissionAction.DELETE_PROJECT
                ),
                "Project owner can delete the project."
        );

        check(
                !manager.hasPermission(
                        collaborator, teamProject, PermissionAction.DELETE_PROJECT
                ),
                "Collaborator cannot delete the project."
        );


        // Review and publishing permissions.
        check(
                manager.hasPermission(
                        creator, teamProject, PermissionAction.SUBMIT_REVIEW
                ),
                "Project owner can submit for review."
        );

        check(
                manager.hasPermission(
                        collaborator, teamProject, PermissionAction.SUBMIT_REVIEW
                ),
                "Creator collaborator can submit for review."
        );

        check(
                !manager.hasPermission(
                        reviewer, teamProject, PermissionAction.SUBMIT_REVIEW
                ),
                "Reviewer cannot submit for review."
        );

        check(
                manager.hasPermission(
                        reviewer, teamProject, PermissionAction.APPROVE
                ),
                "Reviewer can approve submissions."
        );

        check(
                manager.hasPermission(
                        reviewer, teamProject, PermissionAction.REJECT
                ),
                "Reviewer can reject submissions."
        );

        check(
                !manager.hasPermission(
                        creator, teamProject, PermissionAction.APPROVE
                ),
                "Creator cannot approve submissions."
        );

        check(
                !manager.hasPermission(
                        creator, teamProject, PermissionAction.REJECT
                ),
                "Creator cannot reject submissions."
        );

        check(
                manager.hasPermission(
                        outsider, teamProject, PermissionAction.PUBLISH
                ),
                "Publisher can publish projects."
        );

        check(
                !manager.hasPermission(
                        reviewer, teamProject, PermissionAction.PUBLISH
                ),
                "Reviewer cannot publish projects."
        );

        check(
                !manager.hasPermission(
                        creator, teamProject, PermissionAction.PUBLISH
                ),
                "Creator cannot publish projects."
        );


        // requirePermission must reject unauthorized actions.
        boolean denied = false;

        try {
            manager.requirePermission(
                    reviewer, teamProject, PermissionAction.EDIT_PROJECT
            );
        } catch (SecurityException e) {
            denied = true;
        }

        check(
                denied,
                "requirePermission rejects unauthorized interface-based users."
        );


        // Null-input handling.
        check(
                !manager.hasPermission(
                        null, teamProject, PermissionAction.VIEW_PROJECT
                ),
                "Null user is rejected."
        );

        check(
                !manager.hasPermission(
                        creator, teamProject, null
                ),
                "Null permission action is rejected."
        );

        check(
                !manager.hasPermission(
                        creator, null, PermissionAction.VIEW_PROJECT
                ),
                "Null project is rejected for project-specific actions."
        );

        // requirePermission must throw for invalid inputs.
        boolean nullUserDenied = false;

        try {
            manager.requirePermission(
                    null, teamProject, PermissionAction.VIEW_PROJECT
            );
        } catch (SecurityException e) {
            nullUserDenied = true;
        }

        check(nullUserDenied, "requirePermission rejects a null user.");

        boolean nullProjectDenied = false;

        try {
            manager.requirePermission(
                    creator, null, PermissionAction.VIEW_PROJECT
            );
        } catch (SecurityException e) {
            nullProjectDenied = true;
        }

        check(nullProjectDenied, "requirePermission rejects a null project.");

        boolean nullActionDenied = false;

        try {
            manager.requirePermission(
                    creator, teamProject, null
            );
        } catch (SecurityException e) {
            nullActionDenied = true;
        }

        check(nullActionDenied, "requirePermission rejects a null action.");


        System.out.println(
                "\nAll " + checks + " interface compatibility checks passed!"
        );
    }
}
