package shared;

public class MockPermissionChecker implements PermissionChecker {
    @Override
    public boolean can(User u, Action a, Project p) {
        switch (a) {
            case SUBMIT:  return u.getRole() == Role.CREATOR;
            case APPROVE:
            case REJECT:  return u.getRole() == Role.REVIEWER;
            case PUBLISH: return u.getRole() == Role.PUBLISHER;
            default:      return false;
        }
    }
}