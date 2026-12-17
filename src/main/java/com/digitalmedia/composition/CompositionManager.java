package com.digitalmedia.composition;

import com.digitalmedia.assets.Asset;

public class CompositionManager {

    private final Scene rootScene;
    private final Timeline timeline;

    public CompositionManager(String projectName) {
        rootScene = new Scene(projectName);
        timeline = new Timeline();
    }

    public Scene getRootScene() {
        return rootScene;
    }

    // Create a scene directly under the project root
    public Scene createScene(String name) {
        Scene scene = new Scene(name);
        rootScene.addChild(scene);
        return scene;
    }

    // Create a nested scene
    public Scene createNestedScene(Scene parent, String name) {
        if (parent == null) {
            throw new IllegalArgumentException(
                    "Parent scene cannot be null.");
        }

        Scene scene = new Scene(name);
        parent.addChild(scene);
        return scene;
    }

    // Add a track to a scene
    public Track addTrack(Scene scene, String name) {
        if (scene == null) {
            throw new IllegalArgumentException(
                    "Scene cannot be null.");
        }

        Track track = new Track(name);
        scene.addChild(track);
        return track;
    }

    // Add a layer to a track
    public Layer addLayer(Track track, String name) {
        if (track == null) {
            throw new IllegalArgumentException(
                    "Track cannot be null.");
        }

        Layer layer = new Layer(name);
        track.addChild(layer);
        return layer;
    }

    // Add a clip to a layer
    public Clip addClip(
            Layer layer,
            String name,
            Asset asset,
            double startTime,
            double endTime) {

        Clip clip = new Clip(
                name, asset, startTime, endTime);

        timeline.addClip(layer, clip);
        return clip;
    }

    // Timeline controls
    public void removeClip(Layer layer, Clip clip) {
        timeline.removeClip(layer, clip);
    }

    public void moveClip(
            Layer layer, Clip clip, double newStartTime) {
        timeline.moveClip(layer, clip, newStartTime);
    }

    public void trimClipStart(
            Layer layer, Clip clip, double newStartTime) {
        timeline.trimClipStart(layer, clip, newStartTime);
    }

    public void trimClipEnd(
            Layer layer, Clip clip, double newEndTime) {
        timeline.trimClipEnd(layer, clip, newEndTime);
    }

    public void reorderClips(
            Layer layer, int fromIndex, int toIndex) {
        timeline.reorderClips(layer, fromIndex, toIndex);
    }

    // Layer controls
    public void setLayerEnabled(Layer layer, boolean enabled) {
        if (layer == null) {
            throw new IllegalArgumentException(
                    "Layer cannot be null.");
        }

        layer.setEnabled(enabled);
    }

    // Reorder scenes, tracks, or layers inside a container
    public void reorderChildren(
            CompositionContainer container,
            int fromIndex,
            int toIndex) {

        if (container == null) {
            throw new IllegalArgumentException(
                    "Container cannot be null.");
        }

        container.moveChild(fromIndex, toIndex);
    }

    // Display the complete composition tree
    public void displayComposition() {
        System.out.println("=== Project Composition ===");
        rootScene.display("");
    }
}
