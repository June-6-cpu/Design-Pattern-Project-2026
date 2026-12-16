package review;

import shared.*;

public class PendingReviewState extends ReviewState {

    @Override public String name() { return "PENDING_REVIEW"; }

    @Override
    public void approve(ReviewWorkflow wf, UserAccount u, String comment) {
        wf.requirePermission(u, Action.APPROVE);
        wf.addComment(u, comment);
        wf.setState(new ApprovedState());
    }

    @Override
    public void reject(ReviewWorkflow wf, UserAccount u, String comment) {
        wf.requirePermission(u, Action.REJECT);
        if (comment == null || comment.trim().isEmpty())
            throw new IllegalArgumentException("A comment is required when rejecting");
        wf.addComment(u, comment);
        wf.setState(new RejectedState());
    }
}