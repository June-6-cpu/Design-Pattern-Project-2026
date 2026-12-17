package com.digitalmedia.composition;


public class Timeline {

    // Add a clip to a layer.
    public void addClip(Layer layer, Clip clip) {

        if (layer == null || clip == null) {
            throw new IllegalArgumentException(
                "Layer and clip cannot be null."
            );
        }

        layer.addChild(clip);
    }

    // Remove a clip from a layer.
    public void removeClip(Layer layer, Clip clip) {

        checkClipExists(layer, clip);

        layer.removeChild(clip);
    }

    // Move a clip to a new timeline position.
    public void moveClip(Layer layer, Clip clip,
                         double newStartTime) {

        checkClipExists(layer, clip);

        clip.moveTo(newStartTime);
    }

    // Trim the beginning of a clip.
    public void trimClipStart(Layer layer, Clip clip,
                              double newStartTime) {

        checkClipExists(layer, clip);

        clip.trimStart(newStartTime);
    }

    // Trim the end of a clip.
    public void trimClipEnd(Layer layer, Clip clip,
                            double newEndTime) {

        checkClipExists(layer, clip);

        clip.trimEnd(newEndTime);
    }

    // Change the order of clips inside a layer.
    public void reorderClips(Layer layer,
                             int fromIndex,
                             int toIndex) {

        if (layer == null) {
            throw new IllegalArgumentException(
                "Layer cannot be null."
            );
        }

        layer.moveChild(fromIndex, toIndex);
    }

    // Check that the clip belongs to the given layer.
    private void checkClipExists(Layer layer, Clip clip) {

        if (layer == null || clip == null) {
            throw new IllegalArgumentException(
                "Layer and clip cannot be null."
            );
        }

        if (!layer.getChildren().contains(clip)) {
            throw new IllegalArgumentException(
                "Clip does not exist in this layer."
            );
        }
    }
}