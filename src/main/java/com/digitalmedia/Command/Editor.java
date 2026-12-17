package com.digitalmedia.Command;

import com.digitalmedia.Decorator.*;


public class Editor {

    private MediaComponent currentMedia;

    private final CommandHistory history = new CommandHistory();

    public Editor(MediaComponent media) {
        this.currentMedia = media;
    }

    public MediaComponent getCurrentMedia() {
        return currentMedia;
    }

    public void setCurrentMedia(MediaComponent media) {
        this.currentMedia = media;
    }

    public void executeCommand(Command command) {
        history.executeCommand(command);
    }

    public void undo() {
        history.undo();
    }

    public void redo() {
        history.redo();
    }

    public CommandHistory getHistory() {
        return history;
    }
}

