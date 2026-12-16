package com.digitalmedia.review;

import com.digitalmedia.model.UserAccount;
import com.digitalmedia.security.PermissionAction;

public class RejectedState extends ReviewState {

    @Override public String name() { return "REJECTED"; }

    @Override public boolean canEdit() { return true; }

    @Override
    public void submit(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, PermissionAction.SUBMIT_REVIEW);
        wf.log(u.getName() + " resubmitted the project for review");
        wf.setState(new PendingReviewState());
    }
}