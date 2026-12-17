package com.digitalmedia.model;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import com.digitalmedia.assets.Asset;
import java.util.ArrayList;
import java.util.List;

public class Project implements ProjectResource {

    private final String id;
    private String name;
    private String description;
    private final User owner;
    private final Set<User> collaborators;
    private ProjectVisibility visibility;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private final List<Asset> assets = new ArrayList<>();


    public Project(String name, String description, User owner) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name cannot be empty.");
        }

        if (owner == null) {
            throw new IllegalArgumentException("Project must have an owner.");
        }

        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.description = description;
        this.owner = owner;
        this.collaborators = new LinkedHashSet<>();
        this.visibility = ProjectVisibility.PRIVATE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public User getOwner() {
        return owner;
    }

    public Set<User> getCollaborators() {
        return Set.copyOf(collaborators);
    }

    public ProjectVisibility getVisibility() {
        return visibility;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name cannot be empty.");
        }
        this.name = name.trim();
        updateTimestamp();
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public void setVisibility(ProjectVisibility visibility) {
        if (visibility == null) {
            throw new IllegalArgumentException("Visibility cannot be null.");
        }
        this.visibility = visibility;
        updateTimestamp();
    }

    public void addCollaborator(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (user.equals(owner)) {
            throw new IllegalArgumentException("Owner is already part of the project.");
        }

        collaborators.add(user);
        updateTimestamp();
    }

    public void removeCollaborator(User user) {
        if (user == null || !collaborators.contains(user)) {
            throw new IllegalArgumentException("Collaborator not found.");
        }

        collaborators.remove(user);
        updateTimestamp();
    }

    public boolean hasCollaborator(User user) {
        return collaborators.contains(user);
    }

    private void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addAsset(Asset asset) {
        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null.");
        }
        assets.add(asset);
    }

    public List<Asset> getAssets() {
        return List.copyOf(assets);
    }

    public void removeAsset(Asset asset) {
        assets.remove(asset);
    }
}
