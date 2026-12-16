//the context 
package com.digitalmedia.review;

import com.digitalmedia.model.ProjectResource;
import com.digitalmedia.model.UserAccount;
import com.digitalmedia.security.PermissionAction;
import com.digitalmedia.security.PermissionService;

import java.util.*;

public class ReviewWorkflow {

    private ReviewState state = new DraftState();
    private final ProjectResource project;
    private final PermissionService permissions;
    private final List<String> comments = new ArrayList<>();
    private final List<String> history = new ArrayList<>();

    public ReviewWorkflow(ProjectResource project, PermissionService permissions) {
        this.project = project;
        this.permissions = permissions;
    }

    // ---- public API: the GUI buttons call these ----
    public void submit(UserAccount u)                  { state.submit(this, u); }
    public void approve(UserAccount u, String comment) { state.approve(this, u, comment); }
    public void reject(UserAccount u, String comment)  { state.reject(this, u, comment); }
    public void publish(UserAccount u)                 { state.publish(this, u); }

    public ReviewState getState()         { return state; }
    public boolean isEditable()           { return state.canEdit(); }
    public ProjectResource getProject()   { return project; }
    public List<String> getComments()     { return Collections.unmodifiableList(comments); }
    public List<String> getHistory()      { return Collections.unmodifiableList(history); }

    // ---- used by the state classes (same package only) ----
    void setState(ReviewState next) {
        history.add(state.name() + " -> " + next.name());
        this.state = next;
    }

    void requirePermission(UserAccount u, PermissionAction a) {
        if (!permissions.hasPermission(u, project, a))
            throw new UnauthorizedActionException(u.getName() + " is not allowed to " + a);
    }

    void addComment(UserAccount u, String text) {
        if (text != null && !text.trim().isEmpty())
            comments.add(u.getName() + ": " + text.trim());
    }

    void log(String msg) { history.add(msg); }
    
        public boolean canExport() { return state.canExport(); }
}