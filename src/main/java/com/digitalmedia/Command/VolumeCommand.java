package com.digitalmedia.Command;
import com.digitalmedia.Decorator.Decorators.VolumeDecorator;

public class VolumeCommand extends MediaEditCommand {

    public VolumeCommand(Editor editor, double volume) {

        super(editor, media ->
                new VolumeDecorator(media, volume)
        );
    }

    @Override
    public String getDescription() {
        return "Adjust audio volume";
    }
}

