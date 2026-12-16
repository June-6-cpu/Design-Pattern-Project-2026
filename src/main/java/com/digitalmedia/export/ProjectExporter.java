//State decides whether an export may happen, and the Strategy decides how.
package com.digitalmedia.export;

import com.digitalmedia.review.InvalidTransitionException;
import com.digitalmedia.review.ReviewWorkflow;

public class ProjectExporter {

    private final ExportManager manager;

    public ProjectExporter(ExportManager manager) {
        this.manager = manager;
    }

    public ExportManager getExportManager() { return manager; }

    public ExportSummary export(ReviewWorkflow workflow, ExportableProject project) {
        if (!workflow.canExport())
            throw new InvalidTransitionException("Cannot export while in "
                    + workflow.getState() + " state. The project must be approved first.");
        return manager.export(project);
    }
}