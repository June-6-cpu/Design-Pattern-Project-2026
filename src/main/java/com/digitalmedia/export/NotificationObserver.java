package com.digitalmedia.export;

import java.util.ArrayList;
import java.util.List;

public class NotificationObserver implements ExportObserver {

    private final boolean print;
    private final List<String> notifications = new ArrayList<>();

    public NotificationObserver() { this(false); }

    public NotificationObserver(boolean print) { this.print = print; }

    @Override
    public synchronized void update(ExportJob job) {
        String message;
        if (job.getStatus() == ExportStatus.COMPLETED) {
            message = "Export finished: " + job.getSummary();
        } else if (job.getStatus() == ExportStatus.FAILED) {
            message = "Export FAILED: " + job.getProjectName()
                    + " (" + job.getPresetName() + ") - " + job.getErrorMessage();
        } else {
            return;   // only interested in the end of a job
        }
        notifications.add(message);
        if (print) System.out.println("  NOTIFY  " + message);
    }

    public synchronized List<String> getNotifications() { return List.copyOf(notifications); }
}