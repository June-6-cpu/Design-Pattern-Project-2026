package com.digitalmedia.export;

import com.digitalmedia.model.*;
import com.digitalmedia.review.*;
import com.digitalmedia.security.PermissionManager;
import com.digitalmedia.studio.DigitalMediaStudio;

import java.util.List;

public class ExportJobTest {

    static int passed = 0, failed = 0;

    static void check(String label, boolean ok) {
        if (ok) { passed++; System.out.println("  PASS  " + label); }
        else    { failed++; System.out.println("  FAIL  " + label); }
    }

    static class DemoProject implements ExportableProject {
        private final String name;
        DemoProject(String name) { this.name = name; }
        public String getName() { return name; }
        public int getDurationSeconds() { return 90; }
        public double getSourceSizeMb() { return 800.0; }
    }

    public static void main(String[] args) {
        scenarioSuccess();
        scenarioFailure();
        scenarioQueue();
        scenarioFailureDoesNotBlock();
        scenarioDetachAndRerun();
        scenarioReviewGate();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static void scenarioSuccess() {
        System.out.println("Scenario 1: successful export, all three observers");
        ExportManager manager = new ExportManager(new SocialExportStrategy());
        ProgressObserver progress = new ProgressObserver(true);
        NotificationObserver notifications = new NotificationObserver(true);
        JobHistoryObserver history = new JobHistoryObserver();
        manager.addObserver(progress);
        manager.addObserver(notifications);
        manager.addObserver(history);

        ExportJob job = manager.enqueue(new DemoProject("Summer Promo"));
        check("New job starts QUEUED at 0%",
                job.getStatus() == ExportStatus.QUEUED && job.getProgress() == 0);
        manager.runNext();

        List<Integer> values = progress.getProgressValues(job.getId());
        boolean increasing = true;
        for (int i = 1; i < values.size(); i++)
            if (values.get(i) <= values.get(i - 1)) increasing = false;

        check("Job reaches COMPLETED", job.getStatus() == ExportStatus.COMPLETED);
        check("Progress reported 0% to 100% in 11 steps",
                values.size() == 11 && values.get(0) == 0 && values.get(10) == 100);
        check("Progress never goes backwards", increasing);
        check("Output summary produced",
                job.getSummary() != null && job.getSummary().preset().equals("SOCIAL"));
        check("History shows RUNNING then COMPLETED",
                history.getEntries().size() == 2
                        && history.getEntries().get(0).contains("RUNNING")
                        && history.getEntries().get(1).contains("COMPLETED"));
        check("One completion notification",
                notifications.getNotifications().size() == 1
                        && notifications.getNotifications().get(0).contains("finished"));
        System.out.println("  History: " + history.getEntries());
    }

    static void scenarioFailure() {
        System.out.println("Scenario 2: export that fails at 50%");
        ExportManager manager = new ExportManager(new ArchiveExportStrategy());
        ProgressObserver progress = new ProgressObserver(true);
        NotificationObserver notifications = new NotificationObserver(true);
        JobHistoryObserver history = new JobHistoryObserver();
        manager.addObserver(progress);
        manager.addObserver(notifications);
        manager.addObserver(history);

        ExportJob job = manager.enqueue(new DemoProject("Broken Render"));
        job.simulateFailureAt(50);
        manager.runNext();

        List<Integer> values = progress.getProgressValues(job.getId());
        check("Job ends FAILED", job.getStatus() == ExportStatus.FAILED);
        check("Progress stopped at 40%", values.get(values.size() - 1) == 40);
        check("No output summary on failure", job.getSummary() == null);
        check("Error message explains the failure",
                job.getErrorMessage() != null && job.getErrorMessage().contains("50%"));
        check("Failure notification sent",
                notifications.getNotifications().size() == 1
                        && notifications.getNotifications().get(0).contains("FAILED"));
        check("History shows RUNNING then FAILED",
                history.getEntries().size() == 2
                        && history.getEntries().get(1).contains("FAILED"));
    }

    static void scenarioQueue() {
        System.out.println("Scenario 3: queue order and strategy per job");
        ExportManager manager = new ExportManager(new SocialExportStrategy());
        manager.enqueue(new DemoProject("First"));
        manager.setStrategy(new WebExportStrategy());
        manager.enqueue(new DemoProject("Second"));

        check("Two jobs waiting in the queue", manager.getQueue().size() == 2);
        manager.runAll();
        List<ExportJob> jobs = manager.getJobs();
        check("Jobs ran in the order they were queued",
                jobs.get(0).getId() == 1 && jobs.get(1).getId() == 2
                        && jobs.get(0).getStatus() == ExportStatus.COMPLETED
                        && jobs.get(1).getStatus() == ExportStatus.COMPLETED);
        check("Job 1 kept the SOCIAL preset", jobs.get(0).getPresetName().equals("SOCIAL"));
        check("Job 2 kept the WEB preset", jobs.get(1).getPresetName().equals("WEB"));
        check("Queue is empty after runAll", manager.getQueue().isEmpty());
        try { manager.runNext(); check("runNext on an empty queue is rejected", false); }
        catch (IllegalStateException e) { check("runNext on an empty queue is rejected", true); }
    }

    static void scenarioFailureDoesNotBlock() {
        System.out.println("Scenario 4: a failed job does not block the next one");
        ExportManager manager = new ExportManager(new WebExportStrategy());
        ExportJob bad = manager.enqueue(new DemoProject("Bad"));
        ExportJob good = manager.enqueue(new DemoProject("Good"));
        bad.simulateFailureAt(30);
        manager.runAll();
        check("Failed job is marked FAILED", bad.getStatus() == ExportStatus.FAILED);
        check("Next job still completes", good.getStatus() == ExportStatus.COMPLETED);
    }

    static void scenarioDetachAndRerun() {
        System.out.println("Scenario 5: detach an observer, and a job cannot run twice");
        ExportJob job = new ExportJob(1, new DemoProject("Solo"), new WebExportStrategy());
        ProgressObserver progress = new ProgressObserver();
        job.attach(progress);
        job.detach(progress);
        job.run();
        check("Detached observer receives nothing", progress.getProgressValues(1).isEmpty());
        try { job.run(); check("A job cannot run twice", false); }
        catch (IllegalStateException e) { check("A job cannot run twice", true); }
    }

    static void scenarioReviewGate() {
        System.out.println("Scenario 6: queueing is gated by the review workflow");
        DigitalMediaStudio studio = new DigitalMediaStudio();
        User creator = studio.registerUser("Sara", "sara@mail.com", Role.CREATOR);
        User reviewer = studio.registerUser("Omar", "omar@mail.com", Role.REVIEWER);
        Project project = studio.createProject(creator.getId(), "Summer Promo", "Promo video");
        ReviewWorkflow workflow = new ReviewWorkflow(project, new PermissionManager());
        ProjectExporter exporter =
                new ProjectExporter(new ExportManager(new WebExportStrategy()));
        ExportableProject content = new ProjectExportInfo(project, 90, 800.0);

        try { exporter.enqueue(workflow, content); check("Queueing blocked in Draft", false); }
        catch (InvalidTransitionException e) { check("Queueing blocked in Draft", true); }

        workflow.submit(creator);
        workflow.approve(reviewer, "OK");
        ExportJob job = exporter.enqueue(workflow, content);
        check("Queueing allowed once approved", job.getStatus() == ExportStatus.QUEUED);
        exporter.getExportManager().runNext();
        check("Queued job completes", job.getStatus() == ExportStatus.COMPLETED);
    }
}