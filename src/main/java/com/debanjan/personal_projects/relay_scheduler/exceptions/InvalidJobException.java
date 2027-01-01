package com.debanjan.personal_projects.relay_scheduler.exceptions;

public class InvalidJobException extends RuntimeException {
    public InvalidJobException(String message, Throwable cause) {
        super(message, cause);
    }
}
