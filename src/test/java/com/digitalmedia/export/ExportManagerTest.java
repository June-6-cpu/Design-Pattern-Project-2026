//Strategy only: the three presets, switching at runtime, bad input
package com.digitalmedia.export;

public class ExportManagerTest {

    static int passed = 0, failed = 0;

    static void check(String label, boolean condition) {
        if (condition) { passed++; System.out.println("  PASS  " + label); }
        else           { failed++; System.out.println("  FAIL  " + label); }
    }

    // A simple project, standing in for the finished project from Members 3 and 4.
    static class DemoProject implements ExportableProject {
        public String getName() { return "Summer Promo"; }
        public int getDurationSeconds() { return 90; }
        public double getSourceSizeMb() { return 800.0; }
    }

    public static void main(String[] args) {
        ExportableProject project = new DemoProject();

        System.out.println("Scenario 1: each preset produces its own settings");
        ExportSummary social = new ExportManager(new SocialExportStrategy()).export(project);
        ExportSummary web = new ExportManager(new WebExportStrategy()).export(project);
        ExportSummary archive = new ExportManager(new ArchiveExportStrategy()).export(project);
        System.out.println("  " + social);
        System.out.println("  " + web);
        System.out.println("  " + archive);
        check("Social is MP4 1080p", social.settings().format().equals("MP4")
                && social.settings().resolution().equals("1080p"));
        check("Web is MP4", web.settings().format().equals("MP4"));
        check("Archive is MOV", archive.settings().format().equals("MOV"));

        System.out.println("Scenario 2: archive > social > web in size");
        check("Archive is larger than Social", archive.sizeMb() > social.sizeMb());
        check("Social is larger than Web", social.sizeMb() > web.sizeMb());

        System.out.println("Scenario 3: switch strategy at runtime");
        ExportManager manager = new ExportManager(new SocialExportStrategy());
        check("Starts as SOCIAL", manager.export(project).preset().equals("SOCIAL"));
        manager.setStrategy(new WebExportStrategy());
        check("Same manager now exports WEB", manager.export(project).preset().equals("WEB"));

        System.out.println("Scenario 4: invalid input is rejected");
        try { manager.setStrategy(null); check("Null strategy rejected", false); }
        catch (IllegalArgumentException e) { check("Null strategy rejected", true); }
        try { manager.export(null); check("Null project rejected", false); }
        catch (IllegalArgumentException e) { check("Null project rejected", true); }

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}