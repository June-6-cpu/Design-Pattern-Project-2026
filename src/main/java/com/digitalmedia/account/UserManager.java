package com.digitalmedia.account;

import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class UserManager {

    private final Map<String, User> users;

    public UserManager() {
        this.users = new LinkedHashMap<>();
    }

    // Register a new user
    public User registerUser(
            String name, String email, Role role) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty.");
        }

        boolean emailExists = users.values().stream()
                .anyMatch(user ->
                        user.getEmail().equalsIgnoreCase(email.trim()));

        if (emailExists) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        User user = new User(name, email, role);

        users.put(user.getId(), user);

        return user;
    }

    // Find a user by ID
    public User getUserById(String userId) {

        User user = users.get(userId);

        if (user == null) {
            throw new NoSuchElementException(
                    "User not found: " + userId);
        }

        return user;
    }

    // Find a user by email
    public User getUserByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty.");
        }

        return users.values().stream()
                .filter(user -> user.getEmail()
                        .equalsIgnoreCase(email.trim()))
                .findFirst()
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "User not found: " + email));
    }

    // Retrieve all registered users
    public List<User> getAllUsers() {
        return List.copyOf(users.values());
    }

    // Update a user's role
    public void updateUserRole(String userId, Role newRole) {

        User user = getUserById(userId);

        user.setRole(newRole);
    }
}
