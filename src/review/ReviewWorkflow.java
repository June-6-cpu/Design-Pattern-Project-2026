//the context
package review;

import shared.*;
import java.util.*;

public class ReviewWorkflow {

    private ReviewState state = new DraftState();
    private final Project project;
    private final PermissionChecker permissions;
    private final List<String> comments = new ArrayList<>();
    private final List<String> history = new ArrayList<>();

    public ReviewWorkflow(Project project, PermissionChecker permissions) {
        this.project = project;
        this.permissions = permissions;
    }

    // ---- public API: the GUI buttons call these ----
    public void submit(User u)                  { state.submit(this, u); }
    public void approve(User u, String comment) { state.approve(this, u, comment); }
    public void reject(User u, String comment)  { state.reject(this, u, comment); }
    public void publish(User u)                 { state.publish(this, u); }

    public ReviewState getState()     { return state; }
    public boolean isEditable()       { return state.canEdit(); }
    public Project getProject()       { return project; }
    public List<String> getComments() { return Collections.unmodifiableList(comments); }
    public List<String> getHistory()  { return Collections.unmodifiableList(history); }

    // ---- used by the state classes (same package only) ----
    void setState(ReviewState next) {
        history.add(state.name() + " -> " + next.name());
        this.state = next;
    }

    void requirePermission(User u, Action a) {
        if (!permissions.can(u, a, project))
            throw new UnauthorizedActionException(u + " is not allowed to " + a);
    }

    void addComment(User u, String text) {
        if (text != null && !text.trim().isEmpty())
            comments.add(u.getName() + ": " + text.trim());
    }

    void log(String msg) { history.add(msg); }
}