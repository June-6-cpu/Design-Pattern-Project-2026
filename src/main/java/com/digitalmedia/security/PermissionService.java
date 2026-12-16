package com.digitalmedia.security;

import com.digitalmedia.model.ProjectResource;
import com.digitalmedia.model.UserAccount;

public interface PermissionService {

    boolean hasPermission(
            UserAccount user,
            ProjectResource project,
            PermissionAction action
    );

    void requirePermission(
            UserAccount user,
            ProjectResource project,
            PermissionAction action
    );
}