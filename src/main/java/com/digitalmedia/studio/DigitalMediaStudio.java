package com.digitalmedia.studio;

import com.digitalmedia.account.UserManager;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.ProjectVersion;
import com.digitalmedia.model.ProjectVisibility;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.workspace.ProjectWorkspace;
import com.digitalmedia.assets.Asset;
import com.digitalmedia.review.ReviewWorkflow;
import com.digitalmedia.security.PermissionManager;

import com.digitalmedia.export.ExportManager;
import com.digitalmedia.export.ProjectExporter;
import com.digitalmedia.export.ExportStrategy;
import com.digitalmedia.export.SocialExportStrategy;
import com.digitalmedia.export.ExportableProject;
import com.digitalmedia.export.ExportSummary;
import com.digitalmedia.export.ExportJob;
import com.digitalmedia.export.ExportObserver;

import java.util.HashMap;
import java.util.Map;

import java.util.List;

public class DigitalMediaStudio {

    private final UserManager userManager;
    private final ProjectWorkspace projectWorkspace;
    private final PermissionManager permissionManager;
    private final Map<String, ReviewWorkflow> reviewWorkflows;

    private final ExportManager exportManager;
    private final ProjectExporter projectExporter;

    public DigitalMediaStudio() {
        this.userManager = new UserManager();
        this.projectWorkspace = new ProjectWorkspace();
        this.permissionManager = new PermissionManager();
        this.reviewWorkflows = new HashMap<>();

        this.exportManager = new ExportManager(
                new SocialExportStrategy()
        );
        this.projectExporter = new ProjectExporter(exportManager);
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
        reviewWorkflows.remove(projectId);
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

    // Retrieve the latest saved project version
    public ProjectVersion getLatestVersion(
            String projectId, String userId) {

        User user = userManager.getUserById(userId);

        return projectWorkspace.getLatestVersion(
                projectId, user);
    }

    // Import an asset into a project
    public Asset importAsset(
            String projectId, String userId, String filePath) {

        User user = userManager.getUserById(userId);

        return projectWorkspace.importAsset(
                projectId, user, filePath);
    }

    // Create a review workflow for a project
    public ReviewWorkflow createReviewWorkflow(
            String projectId, String userId) {

        User user = userManager.getUserById(userId);
        Project project = projectWorkspace.getProject(projectId, user);

        if (reviewWorkflows.containsKey(projectId)) {
            throw new IllegalStateException(
                    "A review workflow already exists for this project."
            );
        }

        ReviewWorkflow workflow =
                new ReviewWorkflow(project, permissionManager);

        reviewWorkflows.put(projectId, workflow);
        return workflow;
    }

    // Retrieve a project's review workflow
    public ReviewWorkflow getReviewWorkflow(String projectId) {
        ReviewWorkflow workflow = reviewWorkflows.get(projectId);

        if (workflow == null) {
            throw new IllegalArgumentException(
                    "Review workflow not found for this project."
            );
        }

        return workflow;
    }

    // Submit a project for review
    public void submitForReview(String projectId, String userId) {
        User user = userManager.getUserById(userId);
        getReviewWorkflow(projectId).submit(user);
    }

    // Approve a project
    public void approveProject(
            String projectId, String reviewerId, String comment) {

        User reviewer = userManager.getUserById(reviewerId);
        getReviewWorkflow(projectId).approve(reviewer, comment);
    }

    // Reject a project
    public void rejectProject(
            String projectId, String reviewerId, String comment) {

        User reviewer = userManager.getUserById(reviewerId);
        getReviewWorkflow(projectId).reject(reviewer, comment);
    }

    // Publish an approved project
    public void publishProject(String projectId, String publisherId) {
        User publisher = userManager.getUserById(publisherId);
        getReviewWorkflow(projectId).publish(publisher);
    }

    // Change the export preset
    public void setExportStrategy(ExportStrategy strategy) {
        exportManager.setStrategy(strategy);
    }

    // Attach an export observer
    public void addExportObserver(ExportObserver observer) {
        exportManager.addObserver(observer);
    }

    // Export a project immediately (approval required)
    public ExportSummary exportProject(
            String projectId, ExportableProject content) {

        return projectExporter.export(
                getReviewWorkflow(projectId), content
        );
    }

    // Queue an export job (approval required)
    public ExportJob enqueueExport(
            String projectId, ExportableProject content) {

        return projectExporter.enqueue(
                getReviewWorkflow(projectId), content
        );
    }

    // Run the next queued export
    public ExportJob runNextExport() {
        return exportManager.runNext();
    }

    // Run all queued exports
    public void runAllExports() {
        exportManager.runAll();
    }

    // Retrieve export jobs
    public List<ExportJob> getExportJobs() {
        return exportManager.getJobs();
    }

    // Retrieve all registered users
    public List<User> getAllUsers() {
        return userManager.getAllUsers();
    }

    // Retrieve all projects in the workspace
    public List<Project> getAllProjects() {
        return List.copyOf(projectWorkspace.getAllProjects());
    }

    // Update a registered user's role
    public void updateUserRole(String userId, Role newRole) {
        userManager.updateUserRole(userId, newRole);
    }

    public synchronized ReviewWorkflow ensureReviewWorkflow(
            String projectId, String userId) {

        ReviewWorkflow workflow = reviewWorkflows.get(projectId);
        return workflow != null
                ? workflow : createReviewWorkflow(projectId, userId);
    }

    public void removeAsset(
            String projectId, String userId, Asset asset) {

        User user = userManager.getUserById(userId);
        projectWorkspace.removeAsset(projectId, user, asset);
    }

    public void setExportStepDelayMs(int delayMs) {
        exportManager.setStepDelayMs(delayMs);
    }

    public ExportJob runExport(int jobId) {
        return exportManager.runJob(jobId);
    }
}
