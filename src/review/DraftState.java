package review;

import shared.*;

public class DraftState extends ReviewState {

    @Override public String name() { return "DRAFT"; }

    @Override public boolean canEdit() { return true; }

    @Override
    public void submit(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, Action.SUBMIT);
        wf.log(u + " submitted the project for review");
        wf.setState(new PendingReviewState());
    }
}