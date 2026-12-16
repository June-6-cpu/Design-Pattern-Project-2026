package com.digitalmedia.review;

import com.digitalmedia.model.UserAccount;
import com.digitalmedia.security.PermissionAction;

public class PendingReviewState extends ReviewState {

    @Override public String name() { return "PENDING_REVIEW"; }

    @Override
    public void approve(ReviewWorkflow wf, UserAccount u, String comment) {
        wf.requirePermission(u, PermissionAction.APPROVE);
        wf.addComment(u, comment);
        wf.setState(new ApprovedState());
    }

    @Override
    public void reject(ReviewWorkflow wf, UserAccount u, String comment) {
        wf.requirePermission(u, PermissionAction.REJECT);
        if (comment == null || comment.trim().isEmpty())
            throw new IllegalArgumentException("A comment is required when rejecting");
        wf.addComment(u, comment);
        wf.setState(new RejectedState());
    }
}