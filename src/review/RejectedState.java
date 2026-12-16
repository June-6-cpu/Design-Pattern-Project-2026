package review;

import shared.*;

public class RejectedState extends ReviewState {

    @Override public String name() { return "REJECTED"; }

    @Override public boolean canEdit() { return true; }

    @Override
    public void submit(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, Action.SUBMIT);
        wf.log(u + " resubmitted the project for review");
        wf.setState(new PendingReviewState());
    }
}