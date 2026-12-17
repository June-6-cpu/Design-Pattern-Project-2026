
package com.digitalmedia;

import com.digitalmedia.export.*;
import com.digitalmedia.model.*;
import com.digitalmedia.studio.DigitalMediaStudio;
import com.digitalmedia.review.ReviewWorkflow;

public class FacadePublishingTest {

    public static void main(String[] args) {

        DigitalMediaStudio studio = new DigitalMediaStudio();

        // 1. Register users through the Facade
        User creator = studio.registerUser(
                "Sara", "sara@example.com", Role.CREATOR);

        User reviewer = studio.registerUser(
                "Omar", "omar@example.com", Role.REVIEWER);

        User publisher = studio.registerUser(
                "Lina", "lina@example.com", Role.PUBLISHER);

        // 2. Create a project through the Facade
        Project project = studio.createProject(
                creator.getId(), "Final Project", "Facade integration test");

        // 3. Create the review workflow through the Facade
        studio.createReviewWorkflow(project.getId(), creator.getId());

        // 4. Verify export is blocked before approval
        ExportableProject content =
                new ProjectExportInfo(project, 90, 800.0);

        boolean blocked = false;

        try {
            studio.exportProject(project.getId(), content);
        } catch (RuntimeException e) {
            blocked = true;
        }

        if (!blocked) {
            throw new AssertionError("Export should be blocked before approval.");
        }

        // 5. Submit and approve through the Facade
        studio.submitForReview(project.getId(), creator.getId());

        studio.approveProject(
                project.getId(), reviewer.getId(), "Approved");

        // 6. Export using the Social preset
        ExportSummary social =
                studio.exportProject(project.getId(), content);

        System.out.println("State after publishing: "
                + studio.getReviewWorkflow(project.getId()).getState());

        // 7. Change strategy and export using Web
        studio.setExportStrategy(new WebExportStrategy());

        ExportSummary web =
                studio.exportProject(project.getId(), content);

        if (!web.preset().equals("WEB")) {
            throw new AssertionError("Web export failed.");
        }

        // 8. Queue and run an export job through the Facade
        ExportJob job = studio.enqueueExport(project.getId(), content);

        if (job.getStatus() != ExportStatus.QUEUED) {
            throw new AssertionError("Export job was not queued.");
        }

        studio.runNextExport();

        if (job.getStatus() != ExportStatus.COMPLETED
                || job.getProgress() != 100) {
            throw new AssertionError("Queued export did not complete.");
        }

        // 9. Publish through the Facade
        ReviewWorkflow workflowBefore =
                studio.getReviewWorkflow(project.getId());

        if (!workflowBefore.getState().name().equals("APPROVED")) {
            throw new AssertionError("Project should be approved before publishing.");
        }

        studio.publishProject(project.getId(), publisher.getId());

        ReviewWorkflow workflowAfter =
                studio.getReviewWorkflow(project.getId());

        if (!workflowAfter.getState().name().equals("PUBLISHED")) {
            throw new AssertionError("Project publishing failed.");
        }

        if (workflowBefore != workflowAfter) {
            throw new AssertionError("Workflow instance unexpectedly changed.");
        }

        if (studio.getExportJobs().size() != 1) {
            throw new AssertionError("Export job history is incorrect.");
        }

        System.out.println("All Facade publishing tests passed!");
    }
}
