package com.digitalmedia.Command;
import com.digitalmedia.Decorator.*;

import java.util.function.Function;

public abstract class MediaEditCommand implements Command {

    protected final Editor editor;
    private final Function<MediaComponent, MediaComponent> edit;
    private MediaComponent previousMedia;

    public MediaEditCommand(
            Editor editor,
            Function<MediaComponent, MediaComponent> edit) {

        this.editor = editor;
        this.edit = edit;
    }

    @Override
    public void execute() {

        previousMedia = editor.getCurrentMedia();

        MediaComponent editedMedia = edit.apply(previousMedia);

        editor.setCurrentMedia(editedMedia);
    }

    @Override
    public void undo() {

        if (previousMedia != null) {
            editor.setCurrentMedia(previousMedia);
        }
    }
}

