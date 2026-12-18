package com.digitalmedia.export;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JobHistoryObserver implements ExportObserver {

    private final Map<Integer, ExportStatus> lastStatus = new HashMap<>();
    private final List<String> entries = new ArrayList<>();

    @Override
    public synchronized void update(ExportJob job) {
        if (lastStatus.get(job.getId()) == job.getStatus()) return;   // status unchanged
        lastStatus.put(job.getId(), job.getStatus());

        String entry = "Job #" + job.getId() + " [" + job.getProjectName()
                + " / " + job.getPresetName() + "] " + job.getStatus();
        if (job.getStatus() == ExportStatus.FAILED)
            entry += " - " + job.getErrorMessage();
        entries.add(entry);
    }

    public synchronized List<String> getEntries() { return List.copyOf(entries); }
}