package com.digitalmedia.Command;
import com.digitalmedia.Decorator.Decorators.CropDecorator;

public class CropCommand extends MediaEditCommand {

    public CropCommand(
            Editor editor,
            int x,
            int y,
            int width,
            int height) {

        super(editor, media ->
                new CropDecorator(media, x, y, width, height)
        );
    }

    @Override
    public String getDescription() {
        return "Crop image";
    }
}
