package com.digitalmedia.Command;
import com.digitalmedia.Decorator.Decorators.RotateDecorator;

public class RotateCommand extends MediaEditCommand {

    public RotateCommand(Editor editor, double angle) {

        super(editor, media ->
                new RotateDecorator(media, angle)
        );
    }

    @Override
    public String getDescription() {
        return "Rotate image";
    }
}
