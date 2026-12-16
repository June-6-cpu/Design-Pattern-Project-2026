//State only: approval, rejection, invalid transitions, wrong roles
package com.digitalmedia.review;

import com.digitalmedia.model.*;
import com.digitalmedia.security.*;

public class ReviewWorkflowTest {

    static int passed = 0, failed = 0;

    static void expect(String label, Runnable r, Class<? extends RuntimeException> ex) {
        try {
            r.run();
            if (ex == null) ok(label);
            else bad(label + " (expected " + ex.getSimpleName() + ")");
        } catch (RuntimeException e) {
            if (ex != null && ex.isInstance(e)) ok(label + " -> " + e.getMessage());
            else bad(label + " threw " + e);
        }
    }

    static void ok(String s)  { passed++; System.out.println("  PASS  " + s); }
    static void bad(String s) { failed++; System.out.println("  FAIL  " + s); }

    public static void main(String[] args) {
        PermissionService perms = new PermissionManager();
        User creator = new User("Sara", "sara@mail.com", Role.CREATOR);
        User reviewer = new User("Omar", "omar@mail.com", Role.REVIEWER);
        User publisher = new User("Lina", "lina@mail.com", Role.PUBLISHER);

        System.out.println("Scenario 1: approval path");
        ReviewWorkflow wf = new ReviewWorkflow(
                new Project("Promo", "Promo video", creator), perms);
        wf.submit(creator);                 ok("Draft -> " + wf.getState());
        wf.approve(reviewer, "Looks good"); ok("-> " + wf.getState());
        wf.publish(publisher);              ok("-> " + wf.getState());
        expect("Published project is locked", () -> wf.submit(creator),
                InvalidTransitionException.class);

        System.out.println("Scenario 2: rejection and resubmit");
        ReviewWorkflow wf2 = new ReviewWorkflow(
                new Project("Trailer", "Movie trailer", creator), perms);
        wf2.submit(creator);
        expect("Reject without comment", () -> wf2.reject(reviewer, " "),
                IllegalArgumentException.class);
        wf2.reject(reviewer, "Fix audio levels");
        ok("-> " + wf2.getState() + ", editable=" + wf2.isEditable());
        wf2.submit(creator);                ok("Resubmitted -> " + wf2.getState());

        System.out.println("Scenario 3: invalid transitions");
        ReviewWorkflow wf3 = new ReviewWorkflow(
                new Project("Demo", "Demo project", creator), perms);
        expect("Publish from Draft", () -> wf3.publish(publisher),
                InvalidTransitionException.class);
        expect("Approve from Draft", () -> wf3.approve(reviewer, "x"),
                InvalidTransitionException.class);

        System.out.println("Scenario 4: wrong role");
        expect("Reviewer submits", () -> wf3.submit(reviewer),
                UnauthorizedActionException.class);
        wf3.submit(creator);
        expect("Creator approves own work", () -> wf3.approve(creator, "x"),
                UnauthorizedActionException.class);

        System.out.println("\nComments: " + wf2.getComments());
        System.out.println("History:  " + wf.getHistory());
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}