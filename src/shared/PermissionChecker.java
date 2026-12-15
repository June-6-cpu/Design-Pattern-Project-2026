package shared;

public interface PermissionChecker {
    boolean can(User user, Action action, Project project);
}