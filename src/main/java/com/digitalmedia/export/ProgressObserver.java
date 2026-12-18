//concrete observer
package com.digitalmedia.export;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgressObserver implements ExportObserver {

    private final boolean print;
    private final Map<Integer, List<Integer>> progressByJob = new LinkedHashMap<>();

    public ProgressObserver() { this(false); }

    public ProgressObserver(boolean print) { this.print = print; }

    @Override
    public synchronized void update(ExportJob job) {
        List<Integer> values = progressByJob.computeIfAbsent(job.getId(), k -> new ArrayList<>());
        int p = job.getProgress();
        if (!values.isEmpty() && values.get(values.size() - 1) == p) return;  // no change
        values.add(p);
        if (print) System.out.println("  Job #" + job.getId() + " " + render(p));
    }

    public static String render(int percent) {
        int filled = percent / 10;
        return "[" + "#".repeat(filled) + ".".repeat(10 - filled) + "] " + percent + "%";
    }

    public synchronized List<Integer> getProgressValues(int jobId) {
        return List.copyOf(progressByJob.getOrDefault(jobId, List.of()));
    }
}