package com.digitalmedia.rendering;

import com.digitalmedia.Decorator.MediaComponent;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * An immutable snapshot of the final composition, flattened from the Composite
 * timeline (scenes, tracks, layers, clips) into what must appear on screen and
 * be heard, and when.
 *
 * A plan is produced by {@link CompositionRenderPlanner} and consumed by
 * {@link CompositionRenderer}. Because it is a snapshot, later timeline edits
 * do not change an export that was already queued.
 */
public final class RenderPlan {

    public enum VisualKind { IMAGE, VIDEO }

    /** A picture or video on the timeline, with its edit chain (Decorator). */
    public record VisualSegment(String clipName, String assetName, String assetPath,
                                VisualKind kind, double start, double end,
                                String trackName, MediaComponent media,
                                List<String> edits) {
        public double duration() { return end - start; }
    }

    /** A text clip, shown as an overlay while it is active. */
    public record TextSegment(String clipName, String assetPath, String text,
                              double start, double end, String trackName) { }

    /** A background-audio clip with its own edits and the mix volume. */
    public record AudioSegment(String clipName, String assetName, String assetPath,
                               double start, double end, String trackName,
                               MediaComponent media, List<String> edits) {
        public double duration() { return end - start; }
    }

    /** One stretch of time during which the picture on screen does not change. */
    public record Slice(double start, double end, VisualSegment visual,
                        List<TextSegment> texts) {
        public double duration() { return end - start; }
    }

    private final String projectName;
    private final List<VisualSegment> visuals;
    private final List<TextSegment> texts;
    private final List<AudioSegment> audio;
    private final List<String> skippedLayers;
    private final double masterVolume;
    private final double duration;

    RenderPlan(String projectName, List<VisualSegment> visuals,
               List<TextSegment> texts, List<AudioSegment> audio,
               List<String> skippedLayers, double masterVolume) {
        this.projectName = projectName;
        this.visuals = List.copyOf(visuals);
        this.texts = List.copyOf(texts);
        this.audio = List.copyOf(audio);
        this.skippedLayers = List.copyOf(skippedLayers);
        this.masterVolume = masterVolume;

        double visualEnd = 0;
        for (VisualSegment v : visuals) visualEnd = Math.max(visualEnd, v.end());
        for (TextSegment t : texts) visualEnd = Math.max(visualEnd, t.end());
        double audioEnd = 0;
        for (AudioSegment a : audio) audioEnd = Math.max(audioEnd, a.end());

        // The picture decides how long the result is; music is trimmed to fit it.
        this.duration = visualEnd > 0 ? visualEnd : audioEnd;
    }

    public String getProjectName()               { return projectName; }
    public List<VisualSegment> getVisuals()      { return visuals; }
    public List<TextSegment> getTexts()          { return texts; }
    public List<AudioSegment> getAudio()         { return audio; }
    public List<String> getSkippedLayers()       { return skippedLayers; }
    public double getMasterVolume()              { return masterVolume; }
    public double getDuration()                  { return duration; }

    public boolean isEmpty() {
        return visuals.isEmpty() && texts.isEmpty() && audio.isEmpty();
    }

    public int getDurationSecondsCeil() {
        return (int) Math.max(1, Math.ceil(duration));
    }

    /** Where an audio clip really stops once it is trimmed to the result's length. */
    public double effectiveAudioEnd(AudioSegment a) {
        return Math.min(a.end(), duration);
    }

    /** Size of the distinct source files the composition actually uses. */
    public double getSourceSizeMb() {
        Set<String> paths = new LinkedHashSet<>();
        visuals.forEach(v -> paths.add(v.assetPath()));
        audio.forEach(a -> paths.add(a.assetPath()));
        long bytes = 0;
        for (String p : paths) bytes += new File(p).length();
        return bytes / (1024.0 * 1024.0);
    }

    /** Asset file paths that take part in the composition. */
    public Set<String> usedAssetPaths() {
        Set<String> paths = new LinkedHashSet<>();
        visuals.forEach(v -> paths.add(v.assetPath()));
        audio.forEach(a -> paths.add(a.assetPath()));
        texts.forEach(t -> paths.add(t.assetPath()));
        return paths;
    }

    /**
     * Cuts the timeline into consecutive slices. Within a slice the same
     * visual and the same text overlays are on screen, so each slice becomes
     * one rendered frame. Video wins over a picture underneath it, as in the
     * editor's preview.
     */
    public List<Slice> slices() {
        TreeSet<Long> marks = new TreeSet<>();
        marks.add(0L);
        marks.add(micros(duration));
        for (VisualSegment v : visuals) { addMark(marks, v.start()); addMark(marks, v.end()); }
        for (TextSegment t : texts)     { addMark(marks, t.start()); addMark(marks, t.end()); }

        List<Slice> result = new ArrayList<>();
        Long previous = null;
        for (Long mark : marks) {
            if (previous != null && mark > previous) {
                double a = previous / 1_000_000.0;
                double b = mark / 1_000_000.0;
                double mid = (a + b) / 2;
                Slice slice = new Slice(a, b, visualAt(mid), textsAt(mid));
                Slice last = result.isEmpty() ? null : result.get(result.size() - 1);
                if (last != null && last.visual() == slice.visual()
                        && last.texts().equals(slice.texts())) {
                    result.set(result.size() - 1,
                            new Slice(last.start(), b, last.visual(), last.texts()));
                } else {
                    result.add(slice);
                }
            }
            previous = mark;
        }
        return result;
    }

    private void addMark(TreeSet<Long> marks, double seconds) {
        double clamped = Math.max(0, Math.min(duration, seconds));
        marks.add(micros(clamped));
    }

    private static long micros(double seconds) {
        return Math.round(seconds * 1_000_000.0);
    }

    private VisualSegment visualAt(double time) {
        return visuals.stream()
                .filter(v -> time >= v.start() && time < v.end())
                .min(Comparator
                        .comparing((VisualSegment v) -> v.kind() == VisualKind.VIDEO ? 0 : 1)
                        .thenComparingDouble(VisualSegment::start))
                .orElse(null);
    }

    private List<TextSegment> textsAt(double time) {
        return texts.stream()
                .filter(t -> time >= t.start() && time < t.end())
                .sorted(Comparator.comparingDouble(TextSegment::start))
                .toList();
    }

    public String summaryLine() {
        long images = visuals.stream().filter(v -> v.kind() == VisualKind.IMAGE).count();
        long videos = visuals.stream().filter(v -> v.kind() == VisualKind.VIDEO).count();
        return String.format("%d image(s), %d video(s), %d text overlay(s), %d audio track(s), %.1f s",
                images, videos, texts.size(), audio.size(), duration);
    }

    static String time(double seconds) {
        int minutes = (int) (seconds / 60);
        return String.format("%02d:%04.1f", minutes, seconds - minutes * 60);
    }

    /** Human-readable description of the whole composition, for manifests and reports. */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("COMPOSITION: ").append(projectName).append('\n');
        sb.append(String.format("Total duration: %.1f s   |   Mix volume: %.2f%n%n", duration, masterVolume));

        sb.append("Visual sequence (playback order):\n");
        if (visuals.isEmpty()) sb.append("  (none)\n");
        int n = 1;
        for (VisualSegment v : visuals) {
            sb.append(String.format("  %d. [%s - %s] %s  \"%s\"  <- %s  (%s)%n",
                    n++, time(v.start()), time(v.end()), v.kind(),
                    v.clipName(), v.assetName(), v.trackName()));
            if (v.edits().isEmpty()) {
                sb.append("       edits: none\n");
            } else {
                for (String edit : v.edits()) sb.append("       edit: ").append(edit).append('\n');
            }
        }

        sb.append("\nText overlays:\n");
        if (texts.isEmpty()) sb.append("  (none from the text track)\n");
        for (TextSegment t : texts) {
            sb.append(String.format("  - [%s - %s] \"%s\"%n",
                    time(t.start()), time(t.end()), t.text().replace("\n", " / ")));
        }

        sb.append("\nBackground audio:\n");
        if (audio.isEmpty()) sb.append("  (none)\n");
        for (AudioSegment a : audio) {
            double end = effectiveAudioEnd(a);
            sb.append(String.format("  - [%s - %s] \"%s\"  <- %s  volume x%.2f%s%n",
                    time(a.start()), time(end), a.clipName(), a.assetName(), masterVolume,
                    end < a.end() ? "  (trimmed to the picture's length)" : ""));
            for (String edit : a.edits()) sb.append("       edit: ").append(edit).append('\n');
        }

        if (!skippedLayers.isEmpty()) {
            sb.append("\nDisabled layers (left out of the render):\n");
            for (String s : skippedLayers) sb.append("  - ").append(s).append('\n');
        }
        return sb.toString();
    }
}
