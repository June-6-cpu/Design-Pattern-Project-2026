package com.digitalmedia.Command;

public interface Command {
    void execute();

    void undo();

    String getDescription();
}
