package com.dispatchcore.exception;

/**
 * Deliberately generic message ("invalid email or password") regardless of
 * whether the email exists or the password was wrong — avoids user
 * enumeration (confirming which emails are registered via error-message
 * differences is a real, well-known auth vulnerability).
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
