package com.digitalmedia.Command;
import com.digitalmedia.Decorator.Decorators.TextOverlayDecorator;

public class AddTextCommand extends MediaEditCommand {

    public AddTextCommand(
            Editor editor,
            String text,
            int x,
            int y) {

        super(editor, media ->
                new TextOverlayDecorator(media, text, x, y)
        );
    }

    @Override
    public String getDescription() {
        return "Add text overlay";
    }
}

