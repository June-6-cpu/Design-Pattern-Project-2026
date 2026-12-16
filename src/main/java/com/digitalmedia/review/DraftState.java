package com.digitalmedia.review;

import com.digitalmedia.model.UserAccount;
import com.digitalmedia.security.PermissionAction;

public class DraftState extends ReviewState {

    @Override public String name() { return "DRAFT"; }

    @Override public boolean canEdit() { return true; }

    @Override
    public void submit(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, PermissionAction.SUBMIT_REVIEW);
        wf.log(u.getName() + " submitted the project for review");
        wf.setState(new PendingReviewState());
    }
}