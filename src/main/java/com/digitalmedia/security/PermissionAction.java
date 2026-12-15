package com.digitalmedia.security;

public enum PermissionAction {
    CREATE_PROJECT,
    VIEW_PROJECT,
    EDIT_PROJECT,
    DELETE_PROJECT,
    ASSIGN_USERS,
    CHANGE_VISIBILITY,
    CREATE_VERSION,

    // Review and publishing actions
    SUBMIT_REVIEW,
    APPROVE,
    REJECT,
    PUBLISH
}
