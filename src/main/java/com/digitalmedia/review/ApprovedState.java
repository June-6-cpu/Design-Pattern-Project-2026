package com.digitalmedia.review;

import com.digitalmedia.model.UserAccount;
import com.digitalmedia.security.PermissionAction;

public class ApprovedState extends ReviewState {

    @Override public String name() { return "APPROVED"; }

    @Override
    public void publish(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, PermissionAction.PUBLISH);
        wf.log(u.getName() + " published the project");
        wf.setState(new PublishedState());
    }
        @Override public boolean canExport() { return true; }
}