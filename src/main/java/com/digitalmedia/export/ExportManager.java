package com.digitalmedia.export;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ExportManager {

    // ---- Strategy pattern: Context ----
    private ExportStrategy strategy;

    // ---- Job queue (Observer pattern wiring) ----
    private final Deque<ExportJob> queue = new ArrayDeque<>();
    private final List<ExportJob> allJobs = new ArrayList<>();
    private final List<ExportObserver> observers = new ArrayList<>();
    private int nextJobId = 1;
    private int stepDelayMs = 0;

    public ExportManager(ExportStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(ExportStrategy strategy) {
        if (strategy == null)
            throw new IllegalArgumentException("An export strategy is required");
        this.strategy = strategy;
    }

    public ExportStrategy getStrategy() { return strategy; }

    // Immediate export, with no job tracking.
    public ExportSummary export(ExportableProject project) {
        if (project == null)
            throw new IllegalArgumentException("A project is required");
        return strategy.export(project);
    }

    // Observers added here are attached to every job created afterwards.
    public void addObserver(ExportObserver observer) {
        if (observer == null)
            throw new IllegalArgumentException("Observer cannot be null");
        observers.add(observer);
    }

    public void setStepDelayMs(int stepDelayMs) {
        if (stepDelayMs < 0)
            throw new IllegalArgumentException("Delay cannot be negative");
        this.stepDelayMs = stepDelayMs;
    }

    // The job keeps the strategy that was selected when it was queued.
    public synchronized ExportJob enqueue(ExportableProject project) {
        if (project == null)
            throw new IllegalArgumentException("A project is required");
        ExportJob job = new ExportJob(nextJobId++, project, strategy, stepDelayMs);
        for (ExportObserver o : observers) job.attach(o);
        queue.addLast(job);
        allJobs.add(job);
        return job;
    }

    public ExportJob runNext() {
        ExportJob job;
        synchronized (this) { job = queue.pollFirst(); }
        if (job == null)
            throw new IllegalStateException("The export queue is empty");
        job.run();
        return job;
    }

    public void runAll() {
        while (!queue.isEmpty()) runNext();
    }

    public List<ExportJob> getQueue() { return List.copyOf(queue); }

    public synchronized List<ExportJob> getJobs() { return List.copyOf(allJobs); }

    public ExportJob runJob(int id) {
        ExportJob job;
        synchronized (this) {
            job = queue.stream().filter(j -> j.getId() == id).findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Job #" + id + " is not queued"));
            queue.remove(job);
        }
        job.run();
        return job;
    }
}
