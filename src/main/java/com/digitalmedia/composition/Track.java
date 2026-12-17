package com.digitalmedia.composition;


public class Track extends CompositionContainer {

    public Track(String name) {
        super(name);
    }

    @Override
    protected boolean canAccept(CompositionComponent component) {
        return component instanceof Layer;
    }
}