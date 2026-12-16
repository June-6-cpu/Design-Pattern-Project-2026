//Everything together: project, the review workflow, and export
package com.digitalmedia.export;

import com.digitalmedia.model.*;
import com.digitalmedia.review.*;
import com.digitalmedia.security.PermissionManager;
import com.digitalmedia.studio.DigitalMediaStudio;

public class PublishingScenarioTest {

    static int passed = 0, failed = 0;

    static void check(String label, boolean ok) {
        if (ok) { passed++; System.out.println("  PASS  " + label); }
        else    { failed++; System.out.println("  FAIL  " + label); }
    }

    static void expectBlocked(String label, Runnable r) {
        try { r.run(); check(label, false); }
        catch (InvalidTransitionException e) { check(label + " -> " + e.getMessage(), true); }
    }

    public static void main(String[] args) {
        // --- Member 1: accounts and project ---
        DigitalMediaStudio studio = new DigitalMediaStudio();
        User creator = studio.registerUser("Sara", "sara@mail.com", Role.CREATOR);
        User reviewer = studio.registerUser("Omar", "omar@mail.com", Role.REVIEWER);
        User publisher = studio.registerUser("Lina", "lina@mail.com", Role.PUBLISHER);
        Project project = studio.createProject(creator.getId(), "Summer Promo", "Promo video");

        // --- Member 5: review (State) and export (Strategy) ---
        ReviewWorkflow workflow = new ReviewWorkflow(project, new PermissionManager());
        ExportableProject content = new ProjectExportInfo(project, 90, 800.0);
        ProjectExporter exporter =
                new ProjectExporter(new ExportManager(new SocialExportStrategy()));

        System.out.println("Step 1: export is blocked before approval");
        expectBlocked("Export from Draft", () -> exporter.export(workflow, content));
        workflow.submit(creator);
        expectBlocked("Export while Pending Review", () -> exporter.export(workflow, content));

        System.out.println("Step 2: approved, so export with the Social preset");
        workflow.approve(reviewer, "Looks great");
        ExportSummary social = exporter.export(workflow, content);
        System.out.println("  " + social);
        check("Social preset used", social.preset().equals("SOCIAL"));
        check("File name comes from Member 1's project", social.fileName().startsWith("Summer_Promo"));

        System.out.println("Step 3: switch to Archive at runtime");
        exporter.getExportManager().setStrategy(new ArchiveExportStrategy());
        ExportSummary archive = exporter.export(workflow, content);
        System.out.println("  " + archive);
        check("Archive preset used", archive.preset().equals("ARCHIVE"));

        System.out.println("Step 4: published, so Web export still works");
        workflow.publish(publisher);
        exporter.getExportManager().setStrategy(new WebExportStrategy());
        ExportSummary web = exporter.export(workflow, content);
        System.out.println("  " + web);
        check("Web preset used after publishing", web.preset().equals("WEB"));

        System.out.println("\nReview history: " + workflow.getHistory());
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}