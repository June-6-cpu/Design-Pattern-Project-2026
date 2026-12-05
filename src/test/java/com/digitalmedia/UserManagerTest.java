package com.digitalmedia;

import com.digitalmedia.account.UserManager;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;

import java.util.NoSuchElementException;

public class UserManagerTest {

    public static void main(String[] args) {

        UserManager userManager = new UserManager();

        // Test 1: Register a creator
        User creator = userManager.registerUser(
                "Sara", "sara@example.com", Role.CREATOR);

        check(creator != null,
                "User can register successfully.");

        // Test 2: Retrieve user by ID
        check(userManager.getUserById(creator.getId()) == creator,
                "User can be retrieved by ID.");

        // Test 3: Retrieve user by email
        check(userManager.getUserByEmail("sara@example.com") == creator,
                "User can be retrieved by email.");

        // Test 4: Prevent duplicate email registration
        expectIllegalArgumentException(() ->
                        userManager.registerUser(
                                "Another Sara",
                                "sara@example.com",
                                Role.REVIEWER),
                "Duplicate email registration is rejected.");

        // Test 5: Register users with different roles
        User reviewer = userManager.registerUser(
                "Mariam", "mariam@example.com", Role.REVIEWER);

        User publisher = userManager.registerUser(
                "Ahmed", "ahmed@example.com", Role.PUBLISHER);

        check(userManager.getAllUsers().size() == 3,
                "All registered users can be retrieved.");

        // Test 6: Update a user's role
        userManager.updateUserRole(
                reviewer.getId(), Role.CREATOR);

        check(reviewer.getRole() == Role.CREATOR,
                "User role can be updated.");

        // Test 7: Handle unknown user IDs
        expectNoSuchElementException(() ->
                        userManager.getUserById("unknown-id"),
                "Unknown user ID is rejected.");

        // Test 8: Handle unknown email addresses
        expectNoSuchElementException(() ->
                        userManager.getUserByEmail("unknown@example.com"),
                "Unknown email address is rejected.");

        // Test 9: Reject invalid roles
        expectIllegalArgumentException(() ->
                        userManager.updateUserRole(
                                publisher.getId(), null),
                "Null roles are rejected.");

        System.out.println("\nAll account tests completed!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        System.out.println("PASSED: " + message);
    }

    private static void expectIllegalArgumentException(
            Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("FAILED: " + message);
        } catch (IllegalArgumentException exception) {
            System.out.println("PASSED: " + message);
        }
    }

    private static void expectNoSuchElementException(
            Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("FAILED: " + message);
        } catch (NoSuchElementException exception) {
            System.out.println("PASSED: " + message);
        }
    }
}
