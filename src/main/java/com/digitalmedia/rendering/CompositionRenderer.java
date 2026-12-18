package com.digitalmedia.rendering;

import com.digitalmedia.Decorator.MediaOperation;
import com.digitalmedia.Decorator.OperationInterfaces.AudioOperation;
import com.digitalmedia.Decorator.Rendering.AudioRenderer;
import com.digitalmedia.Decorator.Rendering.ImageRenderer;
import com.digitalmedia.rendering.RenderPlan.AudioSegment;
import com.digitalmedia.rendering.RenderPlan.Slice;
import com.digitalmedia.rendering.RenderPlan.TextSegment;
import com.digitalmedia.rendering.RenderPlan.VisualKind;
import com.digitalmedia.rendering.RenderPlan.VisualSegment;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulated renderer: turns a {@link RenderPlan} into ONE finished composition.
 *
 * What it produces (all inside {@code outputDir}):
 *  - final/<name>_slideshow.gif   the whole sequence as a single animation: every
 *                                  picture in timeline order, with its edits applied
 *                                  and text overlays drawn at the right moments
 *  - final/<name>_soundtrack.wav  all audio clips mixed at their timeline positions,
 *                                  with volume applied and trimmed to the picture length
 *  - frames/NNN_*.png             full-resolution frame for each stretch of the timeline
 *  - audio/NN_*.wav               each audio clip after its edits
 *  - final/build_video.txt        the exact command that joins frames + soundtrack
 *                                  into an MP4 if ffmpeg is installed
 *
 * The JDK has no video encoder: the MP4 is built with ffmpeg when it is installed,
 * and otherwise the MP4/MOV container itself is not written
 * here; everything that goes into it is.
 */
public class CompositionRenderer {

    private static final int GIF_MAX_WIDTH = 640;

    private final ImageRenderer imageRenderer = new ImageRenderer();

    /**
     * @param resolution preset resolution text such as "1080p", "720p" or "original resolution"
     * @param baseName   file-name stem for the final outputs
     */
    public RenderedComposition render(RenderPlan plan, String resolution,
                                      String baseName, Path outputDir)
            throws Exception {

        if (plan == null || plan.isEmpty()) {
            throw new IllegalArgumentException("The composition is empty. "
                    + "Place media on the timeline before exporting.");
        }

        Files.createDirectories(outputDir.resolve("frames"));
        Files.createDirectories(outputDir.resolve("final"));

        Map<String, Path> files = new LinkedHashMap<>();
        StringBuilder report = new StringBuilder();
        report.append("RENDER RESULT\n=============\n");

        // ---------- picture ----------
        List<Slice> slices = plan.slices();
        int[] canvas = null;
        List<BufferedImage> gifFrames = new ArrayList<>();
        List<Integer> gifDelays = new ArrayList<>();
        List<String> frameNames = new ArrayList<>();
        List<Double> frameDurations = new ArrayList<>();

        VisualSegment cachedSegment = null;
        BufferedImage cachedImage = null;

        int index = 1;
        for (Slice slice : slices) {
            BufferedImage base = null;
            VisualSegment v = slice.visual();

            if (v != null && v.kind() == VisualKind.IMAGE) {
                if (v != cachedSegment) {
                    cachedImage = imageRenderer.render(v.media());   // Decorator chain applied here
                    cachedSegment = v;
                }
                base = cachedImage;
            }

            if (canvas == null) canvas = canvasSize(resolution, base);

            BufferedImage frame = compose(canvas[0], canvas[1], slice, base);

            String label = v == null ? "blank" : safe(v.clipName());
            String name = String.format("%03d_%s.png", index++, label);
            ImageIO.write(frame, "png", outputDir.resolve("frames").resolve(name).toFile());
            files.put("frames/" + name, outputDir.resolve("frames").resolve(name));
            frameNames.add(name);
            frameDurations.add(slice.duration());

            gifFrames.add(scaleForGif(frame));
            gifDelays.add((int) Math.round(slice.duration() * 100));

            report.append(String.format("  frame %s  %s - %s  %s%s%n", name,
                    RenderPlan.time(slice.start()), RenderPlan.time(slice.end()),
                    v == null ? "(no picture)" : v.kind() + " \"" + v.clipName() + "\"",
                    slice.texts().isEmpty() ? ""
                            : "  + " + slice.texts().size() + " text overlay(s)"));
        }

        String gifName = baseName + "_slideshow.gif";
        Path gif = outputDir.resolve("final").resolve(gifName);
        GifSequenceWriter.write(gifFrames, gifDelays, gif);
        files.put("final/" + gifName, gif);

        // ---------- sound ----------
        String soundName = null;
        boolean hasAudio = false;
        List<Pcm> decoded = new ArrayList<>();
        List<AudioSegment> used = new ArrayList<>();
        int clipNumber = 1;

        for (AudioSegment a : plan.getAudio()) {
            double room = Math.min(a.duration(), plan.getDuration() - a.start());
            if (room <= 0) {
                report.append("  audio \"").append(a.clipName())
                        .append("\" starts after the picture ends: not included\n");
                continue;
            }
            Pcm pcm = decodeAudio(a, plan.getMasterVolume(), room);
            decoded.add(pcm);
            used.add(a);

            String clipFile = String.format("%02d_%s.wav", clipNumber++, safe(a.clipName()));
            Files.createDirectories(outputDir.resolve("audio"));
            Path clipPath = outputDir.resolve("audio").resolve(clipFile);
            writeWav(pcm.data, pcm.format, clipPath);
            files.put("audio/" + clipFile, clipPath);
        }

        if (!decoded.isEmpty()) {
            soundName = baseName + "_soundtrack.wav";
            Path sound = outputDir.resolve("final").resolve(soundName);
            mixdown(plan, used, decoded, sound);
            files.put("final/" + soundName, sound);
            hasAudio = true;
        }

        // ---------- how to build a real video file ----------
        String script = buildScript(baseName, frameNames, frameDurations, soundName);
        Path scriptPath = outputDir.resolve("final").resolve("build_video.txt");
        Files.writeString(scriptPath, script);
        files.put("final/build_video.txt", scriptPath);

        // ---------- one real video file, when ffmpeg is available ----------
        String videoName = baseName + ".mp4";
        boolean videoBuilt = tryBuildVideo(outputDir.resolve("final"), frameNames,
                frameDurations, soundName, videoName);
        if (videoBuilt) {
            files.put("final/" + videoName, outputDir.resolve("final").resolve(videoName));
            files.put("final/frames.txt", outputDir.resolve("final").resolve("frames.txt"));
            report.append("\nFinal video     : final/").append(videoName)
                    .append("  (pictures, text overlays and soundtrack in one MP4)\n");
        } else {
            report.append("\nFinal video     : not created (ffmpeg was not found or failed);\n")
                    .append("                  see final/build_video.txt\n");
        }

        report.append(String.format("%nFinal slideshow : final/%s  (%d frame(s), %.1f s)%n",
                gifName, frameNames.size(), plan.getDuration()));
        report.append(hasAudio
                ? "Final soundtrack: final/" + soundName + "  (mixed at volume "
                + String.format("%.2f", plan.getMasterVolume()) + ")\n"
                : "Final soundtrack: none (no audio on the timeline)\n");
        report.append("\nNote: the JDK cannot encode MP4/MOV itself. When ffmpeg is installed the\n")
                .append("MP4 above is built from the rendered frames and soundtrack; otherwise the\n")
                .append("composition is delivered as a slideshow animation plus a mixed soundtrack.\n")
                .append("Source files were not modified.\n");

        return new RenderedComposition(files, report.toString(), frameNames.size(), hasAudio);
    }

    // ===================================================================
    //  Picture
    // ===================================================================

    private int[] canvasSize(String resolution, BufferedImage firstImage) {
        String r = resolution == null ? "" : resolution.toLowerCase();
        if (r.contains("1080")) return new int[]{1920, 1080};
        if (r.contains("720"))  return new int[]{1280, 720};
        if (r.contains("480"))  return new int[]{854, 480};
        if (firstImage != null) {                         // "original resolution"
            double scale = Math.min(1.0, 3840.0 / firstImage.getWidth());
            int w = Math.max(2, (int) (firstImage.getWidth() * scale)) & ~1;
            int h = Math.max(2, (int) (firstImage.getHeight() * scale)) & ~1;
            return new int[]{w, h};
        }
        return new int[]{1920, 1080};
    }

    private BufferedImage compose(int w, int h, Slice slice, BufferedImage base) {
        BufferedImage frame = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = frame.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);

        VisualSegment v = slice.visual();
        if (base != null) {
            double scale = Math.min((double) w / base.getWidth(), (double) h / base.getHeight());
            int dw = Math.max(1, (int) Math.round(base.getWidth() * scale));
            int dh = Math.max(1, (int) Math.round(base.getHeight() * scale));
            g.drawImage(base, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        } else if (v != null) {
            drawVideoCard(g, w, h, v);
        }

        drawTexts(g, w, h, slice.texts());
        g.dispose();
        return frame;
    }

    // Video can't be decoded here, so a clip is represented by a labelled card.
    private void drawVideoCard(Graphics2D g, int w, int h, VisualSegment v) {
        g.setPaint(new GradientPaint(0, 0, new Color(24, 34, 58), 0, h, new Color(8, 10, 20)));
        g.fillRect(0, 0, w, h);

        int size = Math.max(16, h / 22);
        g.setColor(new Color(210, 220, 240));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size * 2));
        g.drawString("VIDEO CLIP", w / 12, h / 3);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, size));
        int y = h / 3 + size * 2;
        g.drawString(v.clipName() + "  (" + v.assetName() + ")", w / 12, y);
        y += size * 3 / 2;
        g.drawString(String.format("%s - %s", RenderPlan.time(v.start()), RenderPlan.time(v.end())),
                w / 12, y);
        for (String edit : v.edits()) {
            y += size * 3 / 2;
            g.drawString("edit: " + edit, w / 12, y);
        }
    }

    private void drawTexts(Graphics2D g, int w, int h, List<TextSegment> texts) {
        if (texts.isEmpty()) return;

        int size = Math.max(18, h / 20);
        Font font = new Font(Font.SANS_SERIF, Font.BOLD, size);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int maxWidth = (int) (w * 0.88);
        int lineHeight = fm.getHeight();
        int pad = size / 2;

        int bottom = h - size;     // stack overlays upwards from the lower edge
        for (int i = texts.size() - 1; i >= 0; i--) {
            List<String> lines = wrap(texts.get(i).text(), fm, maxWidth);
            int boxHeight = lines.size() * lineHeight + pad * 2;
            int boxWidth = 0;
            for (String line : lines) boxWidth = Math.max(boxWidth, fm.stringWidth(line));
            boxWidth += pad * 2;

            int x = (w - boxWidth) / 2;
            int top = bottom - boxHeight;

            g.setColor(new Color(0, 0, 0, 165));
            g.fillRoundRect(x, top, boxWidth, boxHeight, pad, pad);

            g.setColor(Color.WHITE);
            int y = top + pad + fm.getAscent();
            for (String line : lines) {
                g.drawString(line, (w - fm.stringWidth(line)) / 2, y);
                y += lineHeight;
            }
            bottom = top - pad;
        }
    }

    private List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\\R")) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split("\\s+")) {
                if (word.isEmpty()) continue;
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && fm.stringWidth(candidate) > maxWidth) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(candidate);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    private BufferedImage scaleForGif(BufferedImage frame) {
        if (frame.getWidth() <= GIF_MAX_WIDTH) return frame;
        int w = GIF_MAX_WIDTH;
        int h = Math.max(1, frame.getHeight() * w / frame.getWidth());
        BufferedImage small = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = small.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(frame, 0, 0, w, h, null);
        g.dispose();
        return small;
    }

    // ===================================================================
    //  Sound
    // ===================================================================

    private record Pcm(AudioFormat format, byte[] data) { }

    // Applies the clip's own edits (Decorator chain), then the mix volume,
    // and trims to the time available in the composition.
    private Pcm decodeAudio(AudioSegment a, double volume, double maxSeconds) throws Exception {
        AudioInputStream audio = new AudioRenderer().loadAudio(a.assetPath());
        try {
            for (MediaOperation op : a.media().getOperations()) {
                if (op instanceof AudioOperation audioOp) {
                    AudioInputStream previous = audio;
                    audio = audioOp.apply(audio);
                    if (audio != previous) previous.close();
                }
            }
            AudioInputStream adjusted = AudioRenderer.changeVolume(audio, volume);  // 16-bit PCM
            if (adjusted != audio) audio.close();
            audio = adjusted;

            AudioFormat format = audio.getFormat();
            byte[] data = audio.readAllBytes();

            long maxFrames = (long) Math.floor(maxSeconds * format.getFrameRate());
            long keep = Math.min(maxFrames * format.getFrameSize(), data.length);
            return new Pcm(format, java.util.Arrays.copyOf(data, (int) keep));
        } finally {
            audio.close();
        }
    }

    private void writeWav(byte[] data, AudioFormat format, Path target) throws IOException {
        long frames = data.length / format.getFrameSize();
        try (AudioInputStream stream = new AudioInputStream(
                new ByteArrayInputStream(data), format, frames)) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, target.toFile());
        }
    }

    // Mixes every clip at its timeline position into one track.
    private void mixdown(RenderPlan plan, List<AudioSegment> segments,
                         List<Pcm> clips, Path target) throws IOException {

        AudioFormat first = clips.get(0).format();
        int rate = Math.round(first.getSampleRate());
        int channels = Math.min(2, first.getChannels());

        int totalFrames = (int) Math.ceil(plan.getDuration() * rate);
        int[] mix = new int[totalFrames * channels];

        for (int i = 0; i < clips.size(); i++) {
            short[] samples = convert(clips.get(i), rate, channels);
            int offset = (int) Math.round(segments.get(i).start() * rate) * channels;
            for (int s = 0; s < samples.length && offset + s < mix.length; s++) {
                mix[offset + s] += samples[s];
            }
        }

        byte[] out = new byte[mix.length * 2];
        for (int i = 0; i < mix.length; i++) {
            int v = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, mix[i]));
            out[i * 2] = (byte) (v & 0xFF);
            out[i * 2 + 1] = (byte) ((v >> 8) & 0xFF);
        }

        AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                rate, 16, channels, channels * 2, rate, false);
        writeWav(out, format, target);
    }

    // Converts a clip to the mix's sample rate and channel count.
    private short[] convert(Pcm clip, int rate, int channels) {
        int srcChannels = clip.format().getChannels();
        byte[] d = clip.data();
        int srcFrames = d.length / (2 * srcChannels);
        double ratio = clip.format().getSampleRate() / (double) rate;
        int dstFrames = (int) Math.floor(srcFrames / ratio);
        short[] out = new short[dstFrames * channels];

        for (int f = 0; f < dstFrames; f++) {
            double pos = f * ratio;
            int i0 = (int) pos;
            int i1 = Math.min(i0 + 1, srcFrames - 1);
            double frac = pos - i0;

            for (int c = 0; c < channels; c++) {
                double value;
                if (srcChannels == channels) {
                    value = lerp(sample(d, srcChannels, i0, c), sample(d, srcChannels, i1, c), frac);
                } else if (srcChannels == 1) {
                    value = lerp(sample(d, 1, i0, 0), sample(d, 1, i1, 0), frac);
                } else if (channels == 1) {
                    double sum = 0;
                    for (int sc = 0; sc < srcChannels; sc++) {
                        sum += lerp(sample(d, srcChannels, i0, sc), sample(d, srcChannels, i1, sc), frac);
                    }
                    value = sum / srcChannels;
                } else {
                    int sc = c % srcChannels;
                    value = lerp(sample(d, srcChannels, i0, sc), sample(d, srcChannels, i1, sc), frac);
                }
                out[f * channels + c] = (short) Math.round(value);
            }
        }
        return out;
    }

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    private static short sample(byte[] d, int channels, int frame, int channel) {
        int b = (frame * channels + channel) * 2;
        return (short) ((d[b + 1] << 8) | (d[b] & 0xFF));
    }

    // ===================================================================
    //  Helpers
    // ===================================================================

    private String buildScript(String baseName, List<String> frames,
                               List<Double> durations, String soundName) {
        StringBuilder list = new StringBuilder();
        for (int i = 0; i < frames.size(); i++) {
            list.append("file '../frames/").append(frames.get(i)).append("'\n");
            list.append(String.format(java.util.Locale.ROOT, "duration %.3f%n", durations.get(i)));
        }
        // The concat demuxer needs the last file repeated for its duration to count.
        list.append("file '../frames/").append(frames.get(frames.size() - 1)).append("'\n");

        StringBuilder sb = new StringBuilder();
        sb.append("OPTIONAL: build a real video file from this render\n");
        sb.append("===================================================\n");
        sb.append("Requires ffmpeg. Run from the 'final' folder after unzipping the package.\n\n");
        sb.append("1) Save the lines below as frames.txt:\n\n").append(list).append('\n');
        sb.append("2) Run:\n\n  ffmpeg -f concat -safe 0 -i frames.txt ");
        if (soundName != null) sb.append("-i ").append(soundName).append(' ');
        sb.append("-vf \"fps=30,format=yuv420p\" -c:v libx264 ");
        if (soundName != null) sb.append("-c:a aac -shortest ");
        sb.append(baseName).append(".mp4\n");
        return sb.toString();
    }

    // Joins the rendered frames and soundtrack into one MP4 using ffmpeg, if it
    // is installed. Any failure just means the MP4 is skipped.
    private boolean tryBuildVideo(Path finalDir, List<String> frames, List<Double> durations,
                                  String soundName, String videoName) {
        try {
            StringBuilder list = new StringBuilder();
            for (int i = 0; i < frames.size(); i++) {
                list.append("file '../frames/").append(frames.get(i)).append("'\n");
                list.append(String.format(java.util.Locale.ROOT, "duration %.3f%n", durations.get(i)));
            }
            list.append("file '../frames/").append(frames.get(frames.size() - 1)).append("'\n");
            Files.writeString(finalDir.resolve("frames.txt"), list.toString());

            List<String> cmd = new ArrayList<>(List.of("ffmpeg", "-y", "-loglevel", "error",
                    "-f", "concat", "-safe", "0", "-i", "frames.txt"));
            if (soundName != null) { cmd.add("-i"); cmd.add(soundName); }
            cmd.addAll(List.of("-vf",
                    "fps=30,scale=trunc(iw/2)*2:trunc(ih/2)*2,format=yuv420p",
                    "-c:v", "libx264"));
            if (soundName != null) cmd.addAll(List.of("-c:a", "aac", "-shortest"));
            cmd.add(videoName);

            Process process = new ProcessBuilder(cmd)
                    .directory(finalDir.toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(finalDir.resolve("ffmpeg.log").toFile())
                    .start();

            if (!process.waitFor(180, java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return false;
            }
            Path video = finalDir.resolve(videoName);
            return process.exitValue() == 0 && Files.isRegularFile(video) && Files.size(video) > 0;
        } catch (IOException e) {
            return false;                      // ffmpeg is not installed
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private String safe(String name) {
        String s = name.replaceAll("\\.[A-Za-z0-9]{1,5}$", "")
                .replaceAll("[^A-Za-z0-9_-]+", "_");
        s = s.replaceAll("^_+|_+$", "");
        if (s.isEmpty()) s = "clip";
        return s.length() > 40 ? s.substring(0, 40) : s;
    }
}
