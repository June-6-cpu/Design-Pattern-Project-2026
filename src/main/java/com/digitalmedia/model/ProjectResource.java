package com.digitalmedia.model;

import java.util.Set;

public interface ProjectResource {

    String getId();

    String getName();

    String getDescription();

    UserAccount getOwner();

    Set<? extends UserAccount> getCollaborators();

    ProjectVisibility getVisibility();
}