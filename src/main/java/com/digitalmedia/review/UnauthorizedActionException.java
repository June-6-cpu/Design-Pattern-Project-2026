//Thrown when the action is valid for the state but the wrong role tried it, such as a reviewer submitting.
package com.digitalmedia.review;

public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String msg) { super(msg); }
}