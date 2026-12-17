package com.digitalmedia.Command;
import Decorator.Decorators.EffectDecorator;

public class ApplyEffectCommand extends MediaEditCommand {

    public ApplyEffectCommand(Editor editor, String effect) {

        super(editor, media ->
                new EffectDecorator(media, effect)
        );
    }

    @Override
    public String getDescription() {
        return "Apply image effect";
    }
}

