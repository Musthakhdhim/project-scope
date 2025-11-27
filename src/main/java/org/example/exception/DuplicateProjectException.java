package org.example.exception;

public class DuplicateProjectException extends RuntimeException{
    public DuplicateProjectException(String message) {
        super(message);
    }
}
