package com.digitalmedia.composition;

public class Scene extends CompositionContainer {

    public Scene(String name) {
        super(name);
    }

    @Override
    protected boolean canAccept(CompositionComponent component) {

        return component instanceof Track
                || component instanceof Scene;
    }
}