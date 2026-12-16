package com.digitalmedia.review;

import com.digitalmedia.model.UserAccount;

public abstract class ReviewState {

    // Every state must identify itself.
    public abstract String name();

    // Default: editing is locked. Draft and Rejected override this.
    public boolean canEdit() { return false; }

    // Default: exporting is not allowed. Approved and Published override this.
    public boolean canExport() { return false; }
    
    // Default behavior for every action: not allowed in this state.
    // Concrete states override only the actions they permit.
    public void submit(ReviewWorkflow wf, UserAccount u) { throw invalid("submit"); }
    public void approve(ReviewWorkflow wf, UserAccount u, String comment) { throw invalid("approve"); }
    public void reject(ReviewWorkflow wf, UserAccount u, String comment) { throw invalid("reject"); }
    public void publish(ReviewWorkflow wf, UserAccount u) { throw invalid("publish"); }

    private InvalidTransitionException invalid(String action) {
        return new InvalidTransitionException(
                "Cannot " + action + " while in " + name() + " state");
    }

    @Override
    public String toString() { return name(); }
}