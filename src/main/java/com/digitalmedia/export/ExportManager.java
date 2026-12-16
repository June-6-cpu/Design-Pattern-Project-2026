//the context
package com.digitalmedia.export;

public class ExportManager {

    private ExportStrategy strategy;

    public ExportManager(ExportStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(ExportStrategy strategy) {
        if (strategy == null)
            throw new IllegalArgumentException("An export strategy is required");
        this.strategy = strategy;
    }

    public ExportStrategy getStrategy() { return strategy; }

    public ExportSummary export(ExportableProject project) {
        if (project == null)
            throw new IllegalArgumentException("A project is required");
        return strategy.export(project);
    }
}