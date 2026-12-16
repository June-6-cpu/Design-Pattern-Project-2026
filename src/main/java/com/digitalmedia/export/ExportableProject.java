package com.digitalmedia.export;

public interface ExportableProject {
    String getName();
    int getDurationSeconds();
    double getSourceSizeMb();
}