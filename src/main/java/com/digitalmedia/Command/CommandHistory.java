package com.digitalmedia.Command;


import java.util.ArrayDeque;
import java.util.Deque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    private final List<String> historyLog = new ArrayList<>();

    public void executeCommand(Command command) {

        command.execute();

        undoStack.push(command);
        redoStack.clear();

        historyLog.add("Executed: " + command.getDescription());
    }

    public void undo() {

        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }

        Command command = undoStack.pop();

        command.undo();

        redoStack.push(command);

        historyLog.add("Undone: " + command.getDescription());
    }

    public void redo() {

        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo.");
            return;
        }

        Command command = redoStack.pop();

        command.execute();

        undoStack.push(command);

        historyLog.add("Redone: " + command.getDescription());
    }

    public List<String> getHistoryLog() {
        return Collections.unmodifiableList(historyLog);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}

