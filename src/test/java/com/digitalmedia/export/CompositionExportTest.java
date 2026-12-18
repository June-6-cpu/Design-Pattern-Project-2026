package com.digitalmedia.export;

import com.digitalmedia.Command.AddTextCommand;
import com.digitalmedia.Command.ApplyEffectCommand;
import com.digitalmedia.Command.Editor;
import com.digitalmedia.Command.RotateCommand;
import com.digitalmedia.Decorator.OriginalMedia;
import com.digitalmedia.assets.Asset;
import com.digitalmedia.composition.CompositionManager;
import com.digitalmedia.composition.Layer;
import com.digitalmedia.composition.Scene;
import com.digitalmedia.composition.Track;
import com.digitalmedia.importers.AudioImporter;
import com.digitalmedia.importers.ImageImporter;
import com.digitalmedia.importers.TextImporter;
import com.digitalmedia.model.Project;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import com.digitalmedia.rendering.CompositionRenderPlanner;
import com.digitalmedia.rendering.CompositionRenderer;
import com.digitalmedia.rendering.RenderPlan;
import com.digitalmedia.rendering.RenderedComposition;
import com.digitalmedia.studio.DigitalMediaStudio;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Export must produce the project's FINAL COMPOSITION (timeline order, edits,
 * text overlays, background audio), never one file per imported asset.
 *
 * Scenario: Picture 1 -> Picture 2 -> Picture 3 in sequence, background music,
 * text overlays, a rotation, a grayscale effect and a text edit on pictures.
 */
public class CompositionExportTest {

    static int passed = 0, failed = 0;

    static void check(String label, boolean ok) {
        if (ok) { passed++; System.out.println("  PASS  " + label); }
        else    { failed++; System.out.println("  FAIL  " + label); }
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Path dir = Files.createTempDirectory("composition-test");
        try {
            run(dir);
        } finally {
            try (var walk = Files.walk(dir)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static Path picture(Path dir, String name, Color color) throws Exception {
        BufferedImage img = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 800, 600);
        g.dispose();
        Path p = dir.resolve(name);
        ImageIO.write(img, "png", p.toFile());
        return p;
    }

    static Path wav(Path dir, String name, int seconds, float rate) throws Exception {
        int frames = (int) (seconds * rate);
        byte[] data = new byte[frames * 2];
        for (int i = 0; i < frames; i++) {
            short v = (short) (Math.sin(2 * Math.PI * 440 * i / rate) * 12000);
            data[i * 2] = (byte) (v & 0xFF);
            data[i * 2 + 1] = (byte) ((v >> 8) & 0xFF);
        }
        AudioFormat fmt = new AudioFormat(rate, 16, 1, true, false);
        Path p = dir.resolve(name);
        AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(data), fmt, frames),
                javax.sound.sampled.AudioFileFormat.Type.WAVE, p.toFile());
        return p;
    }

    static Path text(Path dir, String name, String content) throws Exception {
        Path p = dir.resolve(name);
        Files.writeString(p, content);
        return p;
    }

    static void run(Path dir) throws Exception {
        System.out.println("== Final composition export ==");

        Asset pic1 = new ImageImporter().importAsset(picture(dir, "picture1.png", Color.RED).toString());
        Asset pic2 = new ImageImporter().importAsset(picture(dir, "picture2.png", Color.GREEN).toString());
        Asset pic3 = new ImageImporter().importAsset(picture(dir, "picture3.png", Color.BLUE).toString());
        Asset unused = new ImageImporter().importAsset(picture(dir, "unused.png", Color.YELLOW).toString());
        Asset music = new AudioImporter().importAsset(wav(dir, "music.wav", 30, 22050f).toString());
        Asset title = new TextImporter().importAsset(text(dir, "title.txt", "Summer 2026").toString());
        Asset outro = new TextImporter().importAsset(text(dir, "outro.txt", "Thanks for watching").toString());

        // ---- timeline, built like the editor builds it ----
        CompositionManager manager = new CompositionManager("Holiday");
        Scene scene = manager.getRootScene();
        Track imageTrack = manager.addTrack(scene, "Image Track");
        Track audioTrack = manager.addTrack(scene, "Audio Track");
        Track textTrack = manager.addTrack(scene, "Text Track");
        Layer imageLayer = manager.addLayer(imageTrack, "Image Layer");
        Layer audioLayer = manager.addLayer(audioTrack, "Audio Layer");
        Layer textLayer = manager.addLayer(textTrack, "Text Layer");
        Layer hiddenLayer = manager.addLayer(imageTrack, "Hidden Layer");

        // Added out of order on purpose: the timeline positions decide the order.
        manager.addClip(imageLayer, "Picture 3", pic3, 10, 15);
        manager.addClip(imageLayer, "Picture 1", pic1, 0, 5);
        manager.addClip(imageLayer, "Picture 2", pic2, 5, 10);
        manager.addClip(audioLayer, "Background music", music, 0, 30);
        manager.addClip(textLayer, "Title", title, 2, 4);
        manager.addClip(textLayer, "Outro", outro, 7, 12);
        manager.addClip(hiddenLayer, "Hidden picture", unused, 0, 15);
        manager.setLayerEnabled(hiddenLayer, false);

        // ---- edits (Command + Decorator), keyed by asset path ----
        Map<String, Editor> editors = new HashMap<>();
        Editor e1 = new Editor(new OriginalMedia(Path.of(pic1.getFilePath()), "IMAGE"));
        e1.executeCommand(new AddTextCommand(e1, "Edited in picture 1", 40, 60));
        editors.put(pic1.getFilePath(), e1);
        Editor e2 = new Editor(new OriginalMedia(Path.of(pic2.getFilePath()), "IMAGE"));
        e2.executeCommand(new ApplyEffectCommand(e2, "grayscale"));
        editors.put(pic2.getFilePath(), e2);
        Editor e3 = new Editor(new OriginalMedia(Path.of(pic3.getFilePath()), "IMAGE"));
        e3.executeCommand(new RotateCommand(e3, 90));
        editors.put(pic3.getFilePath(), e3);

        RenderPlan plan = new CompositionRenderPlanner().plan("Holiday", scene,
                asset -> {
                    Editor ed = editors.get(asset.getFilePath());
                    return ed == null ? null : ed.getCurrentMedia();
                }, 0.5);

        // ---- the plan reflects the timeline ----
        List<String> order = new ArrayList<>();
        plan.getVisuals().forEach(v -> order.add(v.clipName()));
        check("pictures are in timeline order, not insertion order",
                order.equals(List.of("Picture 1", "Picture 2", "Picture 3")));
        check("disabled layer is left out", !order.contains("Hidden picture")
                && plan.getSkippedLayers().size() == 1);
        check("duration follows the pictures (15 s), not the 30 s music",
                Math.abs(plan.getDuration() - 15.0) < 1e-9);
        check("text overlays come from the text track", plan.getTexts().size() == 2
                && plan.getTexts().get(0).text().equals("Summer 2026"));
        check("edits are attached to the right clip",
                plan.getVisuals().get(0).edits().contains("Add text: Edited in picture 1")
                        && plan.getVisuals().get(1).edits().get(0).contains("grayscale")
                        && plan.getVisuals().get(2).edits().get(0).contains("Rotate"));
        check("unused assets are not part of the composition",
                !plan.usedAssetPaths().contains(unused.getFilePath()));
        check("7 slices: picture changes and text appears/disappears",
                plan.slices().size() == 7);

        // ---- Strategy + Observer integration ----
        ExportManager exportManager = new ExportManager(new SocialExportStrategy());
        ProgressObserver progress = new ProgressObserver();
        NotificationObserver notifications = new NotificationObserver();
        exportManager.addObserver(progress);
        exportManager.addObserver(notifications);

        Project project = new Project("Holiday", "test",
                new User("Tester", "t@example.com", Role.CREATOR));
        CompositionExportInfo info = new CompositionExportInfo(project, plan);
        ExportJob job = exportManager.enqueue(info);
        exportManager.runAll();

        check("job completes and reports 100%", job.getStatus() == ExportStatus.COMPLETED
                && progress.getProgressValues(job.getId()).contains(100));
        check("summary uses the composition's duration (15 s)",
                job.getSummary().durationSeconds() == 15);
        check("observers were notified", notifications.getNotifications().size() == 1);

        // all three presets work on the same composition
        for (ExportStrategy s : List.of(new WebExportStrategy(), new ArchiveExportStrategy())) {
            exportManager.setStrategy(s);
            ExportSummary summary = exportManager.export(info);
            check(s.getPresetName() + " preset summarises the composition",
                    summary.durationSeconds() == 15);
        }

        // ---- render and package ----
        Path out = dir.resolve("render");
        RenderedComposition rendered = new CompositionRenderer()
                .render(plan, "720p", "Holiday_social", out);

        Path zip = dir.resolve("package.zip");
        ExportPackageWriter.write(zip, plan.describe() + rendered.report(), rendered.files());

        List<String> entries = new ArrayList<>();
        try (ZipFile z = new ZipFile(zip.toFile())) {
            z.stream().map(ZipEntry::getName).forEach(entries::add);
        }

        long gifs = entries.stream().filter(n -> n.endsWith(".gif")).count();
        check("exactly one finished slideshow", gifs == 1);
        check("exactly one mixed soundtrack",
                entries.stream().filter(n -> n.startsWith("final/") && n.endsWith(".wav")).count() == 1);
        check("original asset files are NOT copied one by one",
                entries.stream().noneMatch(n -> n.startsWith("media/") || n.endsWith("picture1.png")));
        check("7 frames rendered in order", rendered.frameCount() == 7
                && entries.stream().filter(n -> n.startsWith("frames/")).count() == 7);
        check("frames are numbered in timeline order",
                entries.stream().filter(n -> n.startsWith("frames/")).toList()
                        .equals(entries.stream().filter(n -> n.startsWith("frames/")).sorted().toList()));
        check("manifest is included", entries.contains("manifest.txt"));

        // ---- the GIF really contains the whole sequence ----
        Path gif = rendered.files().get("final/Holiday_social_slideshow.gif");
        int gifFrames;
        try (ImageInputStream in = ImageIO.createImageInputStream(gif.toFile())) {
            ImageReader r = ImageIO.getImageReadersByFormatName("gif").next();
            r.setInput(in);
            gifFrames = r.getNumImages(true);
        }
        check("animated slideshow holds every frame", gifFrames == 7);

        // ---- pixels prove edits and overlays were applied ----
        List<Path> frames = rendered.files().entrySet().stream()
                .filter(en -> en.getKey().startsWith("frames/"))
                .map(Map.Entry::getValue).toList();
        BufferedImage f0 = ImageIO.read(frames.get(0).toFile());   // picture 1, no text overlay
        BufferedImage f1 = ImageIO.read(frames.get(1).toFile());   // picture 1 + "Summer 2026"
        BufferedImage f3 = ImageIO.read(frames.get(3).toFile());   // picture 2 (grayscale)
        BufferedImage f6 = ImageIO.read(frames.get(6).toFile());   // picture 3 (rotated 90)

        check("first frame shows picture 1 (red)", dominant(f0, 640, 360) == 'R');
        check("text overlay changes the lower part of the frame",
                regionDiffers(f0, f1, 0, f0.getHeight() * 3 / 4, f0.getWidth(), f0.getHeight() / 4));
        check("picture 2 is grayscale (effect applied)", isGray(f3.getRGB(640, 360)));
        check("last frame shows picture 3 (blue)", dominant(f6, 640, 360) == 'B');
        check("rotation changed the picture's shape (black side bars)",
                (f6.getRGB(20, 360) & 0xFFFFFF) == 0);

        // ---- soundtrack: mixed to picture length, volume applied ----
        Path sound = rendered.files().get("final/Holiday_social_soundtrack.wav");
        try (AudioInputStream a = AudioSystem.getAudioInputStream(sound.toFile())) {
            double seconds = a.getFrameLength() / a.getFormat().getFrameRate();
            check("soundtrack is trimmed to the 15 s composition", Math.abs(seconds - 15.0) < 0.05);
            byte[] data = a.readAllBytes();
            int peak = 0;
            for (int i = 0; i + 1 < data.length; i += 2) {
                peak = Math.max(peak, Math.abs((short) ((data[i + 1] << 8) | (data[i] & 0xFF))));
            }
            check("volume 0.5 applied (peak ~6000 instead of ~12000)", peak > 5000 && peak < 7000);
        }

        // ---- guard rails ----
        boolean threw = false;
        try { new CompositionExportInfo(project,
                new CompositionRenderPlanner().plan("Empty", new Scene("Empty"), null, 1.0)); }
        catch (IllegalArgumentException ex) { threw = true; }
        check("an empty timeline cannot be exported", threw);

        Files.delete(Path.of(pic2.getFilePath()));
        threw = false;
        try { new CompositionRenderPlanner().plan("Holiday", scene, null, 1.0); }
        catch (IllegalStateException ex) { threw = ex.getMessage().contains("missing"); }
        check("a missing source file is reported before rendering", threw);

        // ---- nested composition ----
        Scene root = new Scene("Parent");
        CompositionManager nm = new CompositionManager("Parent");
        Track pt = nm.addTrack(nm.getRootScene(), "Image Track");
        Layer pl = nm.addLayer(pt, "L");
        nm.addClip(pl, "Intro", pic1, 0, 4);
        Scene nested = nm.createNestedScene(nm.getRootScene(), "Chapter 2");
        Track nt = nm.addTrack(nested, "Image Track");
        Layer nl = nm.addLayer(nt, "L");
        nm.addClip(nl, "Chapter pic", pic3, 0, 3);
        RenderPlan nestedPlan = new CompositionRenderPlanner()
                .plan("Parent", nm.getRootScene(), null, 1.0);
        check("nested scene plays after the content before it",
                nestedPlan.getVisuals().size() == 2
                        && Math.abs(nestedPlan.getVisuals().get(1).start() - 4.0) < 1e-9
                        && Math.abs(nestedPlan.getDuration() - 7.0) < 1e-9);
    }

    static char dominant(BufferedImage img, int x, int y) {
        int rgb = img.getRGB(x, y);
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        if (r > g && r > b) return 'R';
        if (g > r && g > b) return 'G';
        if (b > r && b > g) return 'B';
        return '?';
    }

    static boolean isGray(int rgb) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        return Math.abs(r - g) < 6 && Math.abs(g - b) < 6 && r > 20;
    }

    static boolean regionDiffers(BufferedImage a, BufferedImage b, int x, int y, int w, int h) {
        for (int j = y; j < y + h; j += 3)
            for (int i = x; i < x + w; i += 3)
                if (a.getRGB(i, j) != b.getRGB(i, j)) return true;
        return false;
    }
}
