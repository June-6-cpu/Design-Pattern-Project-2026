package review;

import shared.*;

public class ApprovedState extends ReviewState {

    @Override public String name() { return "APPROVED"; }

    @Override
    public void publish(ReviewWorkflow wf, UserAccount u) {
        wf.requirePermission(u, Action.PUBLISH);
        wf.log(u + " published the project");
        wf.setState(new PublishedState());
    }
}