//observer subject
package com.digitalmedia.export;

import java.util.ArrayList;
import java.util.List;

public class ExportJob {

    private static final int STEP = 10;

    private final int id;
    private final ExportableProject project;
    private final ExportStrategy strategy;
    private final int stepDelayMs;
    private final List<ExportObserver> observers = new ArrayList<>();

    private volatile ExportStatus status = ExportStatus.QUEUED;
    private volatile int progress = 0;
    private volatile ExportSummary summary;
    private volatile String errorMessage;
    private int failAtPercent = -1;

    public ExportJob(int id, ExportableProject project, ExportStrategy strategy) {
        this(id, project, strategy, 0);
    }

    public ExportJob(int id, ExportableProject project, ExportStrategy strategy, int stepDelayMs) {
        if (project == null || strategy == null)
            throw new IllegalArgumentException("A project and a strategy are required");
        if (stepDelayMs < 0)
            throw new IllegalArgumentException("Delay cannot be negative");
        this.id = id;
        this.project = project;
        this.strategy = strategy;
        this.stepDelayMs = stepDelayMs;
    }

    // ---- Observer pattern: Subject operations ----
    public void attach(ExportObserver observer) {
        if (observer == null)
            throw new IllegalArgumentException("Observer cannot be null");
        if (!observers.contains(observer)) observers.add(observer);
    }

    public void detach(ExportObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (ExportObserver o : new ArrayList<>(observers)) o.update(this);
    }

    // ---- Make the next run fail, so a failure can be demonstrated on demand ----
    public void simulateFailureAt(int percent) {
        if (status != ExportStatus.QUEUED)
            throw new IllegalStateException("Only a queued job can be set to fail");
        if (percent < 1 || percent > 99)
            throw new IllegalArgumentException("Failure point must be between 1 and 99");
        this.failAtPercent = percent;
    }

    // ---- Simulated export: 0% to 100% in steps of 10, notifying on every change ----
    public void run() {
        if (status != ExportStatus.QUEUED)
            throw new IllegalStateException("Job #" + id + " is already " + status);

        status = ExportStatus.RUNNING;
        notifyObservers();

        try {
            for (int p = STEP; p <= 100; p += STEP) {
                pause();
                if (failAtPercent > 0 && p >= failAtPercent)
                    throw new IllegalStateException(
                            "Simulated failure at " + p + "%: corrupt render data");
                progress = p;
                notifyObservers();
            }
            summary = strategy.export(project);
            status = ExportStatus.COMPLETED;
        } catch (RuntimeException e) {
            errorMessage = e.getMessage();
            status = ExportStatus.FAILED;
        }
        notifyObservers();
    }

    private void pause() {
        if (stepDelayMs <= 0) return;
        try {
            Thread.sleep(stepDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Export interrupted");
        }
    }

    // ---- State that observers read ----
    public ExportableProject getExportableProject() { return project; }
    public int getId()                 { return id; }
    public ExportStatus getStatus()    { return status; }
    public int getProgress()           { return progress; }
    public ExportSummary getSummary()  { return summary; }
    public String getErrorMessage()    { return errorMessage; }
    public String getProjectName()     { return project.getName(); }
    public String getPresetName()      { return strategy.getPresetName(); }

    @Override
    public String toString() {
        return "Job #" + id + " [" + getProjectName() + " / " + getPresetName() + "] "
                + status + " " + progress + "%";
    }
}