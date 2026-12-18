package com.digitalmedia.rendering;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OriginalMedia;
import com.digitalmedia.assets.Asset;
import com.digitalmedia.composition.Clip;
import com.digitalmedia.composition.CompositionComponent;
import com.digitalmedia.composition.Layer;
import com.digitalmedia.composition.Scene;
import com.digitalmedia.composition.Track;
import com.digitalmedia.rendering.RenderPlan.AudioSegment;
import com.digitalmedia.rendering.RenderPlan.TextSegment;
import com.digitalmedia.rendering.RenderPlan.VisualKind;
import com.digitalmedia.rendering.RenderPlan.VisualSegment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Walks the Composite timeline (Scene -> Track -> Layer -> Clip) and flattens
 * it into a {@link RenderPlan}.
 *
 * Rules:
 *  - Clip times are positions on the timeline, so clips are ordered by start time.
 *  - A disabled layer is left out, exactly as in the editor's preview.
 *  - A scene nested inside another scene plays after the content that precedes
 *    it in its parent; its own clip times are relative to that moment.
 *  - Each clip is rendered from its edited version (Decorator chain) when the
 *    user edited the asset, otherwise from the original file.
 */
public class CompositionRenderPlanner {

    private static final int MAX_TEXT_CHARS = 300;

    public RenderPlan plan(String projectName, Scene root,
                           MediaEditResolver edits, double masterVolume) {
        if (root == null) {
            throw new IllegalArgumentException("A composition is required");
        }
        if (masterVolume < 0) {
            throw new IllegalArgumentException("Volume cannot be negative");
        }
        MediaEditResolver resolver = edits == null ? MediaEditResolver.NONE : edits;

        Collector c = new Collector(resolver);
        collectScene(root, 0.0, c);

        Comparator<Double> byTime = Double::compare;
        c.visuals.sort(Comparator.comparing(VisualSegment::start, byTime));
        c.texts.sort(Comparator.comparing(TextSegment::start, byTime));
        c.audio.sort(Comparator.comparing(AudioSegment::start, byTime));

        return new RenderPlan(projectName, c.visuals, c.texts, c.audio,
                c.skipped, masterVolume);
    }

    // Returns the time at which the scene's content ends.
    private double collectScene(Scene scene, double offset, Collector c) {
        double end = offset;
        for (CompositionComponent child : scene.getChildren()) {
            if (child instanceof Track track) {
                end = Math.max(end, collectTrack(track, offset, c));
            } else if (child instanceof Scene nested) {
                end = Math.max(end, collectScene(nested, end, c));
            }
        }
        return end;
    }

    private double collectTrack(Track track, double offset, Collector c) {
        double end = offset;
        for (CompositionComponent child : track.getChildren()) {
            if (!(child instanceof Layer layer)) continue;

            if (!layer.isEnabled()) {
                c.skipped.add(track.getName() + " / " + layer.getName());
                continue;
            }
            for (CompositionComponent item : layer.getChildren()) {
                if (item instanceof Clip clip) {
                    end = Math.max(end, collectClip(clip, track, offset, c));
                }
            }
        }
        return end;
    }

    private double collectClip(Clip clip, Track track, double offset, Collector c) {
        Asset asset = clip.getAsset();
        double start = offset + clip.getStartTime();
        double end = offset + clip.getEndTime();
        String type = asset.getFileType().toUpperCase();

        switch (type) {
            case "IMAGE", "VIDEO" -> {
                requireFile(asset);
                MediaComponent media = mediaFor(asset, type, c);
                c.visuals.add(new VisualSegment(clip.getName(), asset.getFileName(),
                        asset.getFilePath(), VisualKind.valueOf(type), start, end,
                        track.getName(), media, describe(media)));
            }
            case "AUDIO" -> {
                requireFile(asset);
                MediaComponent media = mediaFor(asset, type, c);
                c.audio.add(new AudioSegment(clip.getName(), asset.getFileName(),
                        asset.getFilePath(), start, end, track.getName(),
                        media, describe(media)));
            }
            case "TEXT" -> c.texts.add(new TextSegment(clip.getName(), asset.getFilePath(),
                    readText(asset, clip), start, end, track.getName()));
            default -> throw new IllegalStateException(
                    "Cannot render a clip of type " + asset.getFileType());
        }
        return end;
    }

    private MediaComponent mediaFor(Asset asset, String type, Collector c) {
        MediaComponent edited = c.edits.editedMediaFor(asset);
        if (edited != null && edited.getMediaType().equalsIgnoreCase(type)) {
            return edited;
        }
        return new OriginalMedia(Path.of(asset.getFilePath()), type);
    }

    private List<String> describe(MediaComponent media) {
        List<String> result = new ArrayList<>();
        for (MediaOperation op : media.getOperations()) result.add(op.getDescription());
        return result;
    }

    private void requireFile(Asset asset) {
        if (!Files.isRegularFile(Path.of(asset.getFilePath()))) {
            throw new IllegalStateException(
                    "Source file is missing: " + asset.getFilePath());
        }
    }

    private String readText(Asset asset, Clip clip) {
        try {
            String text = Files.readString(Path.of(asset.getFilePath())).strip();
            if (text.isEmpty()) return clip.getName();
            return text.length() > MAX_TEXT_CHARS
                    ? text.substring(0, MAX_TEXT_CHARS) + "..." : text;
        } catch (IOException | RuntimeException e) {
            return clip.getName();
        }
    }

    private static final class Collector {
        final MediaEditResolver edits;
        final List<VisualSegment> visuals = new ArrayList<>();
        final List<TextSegment> texts = new ArrayList<>();
        final List<AudioSegment> audio = new ArrayList<>();
        final List<String> skipped = new ArrayList<>();

        Collector(MediaEditResolver edits) { this.edits = edits; }
    }
}
