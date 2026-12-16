//Thrown when an action isn't allowed in the current state, such as publishing a Draft. 
// It is what makes the invalid transitions real instead of just changing a status string.
package com.digitalmedia.review;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(String msg) { super(msg); }
}