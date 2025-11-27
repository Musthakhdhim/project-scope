package org.example.exception;

public class MissingRemarksException extends RuntimeException{
    public MissingRemarksException(String message) {
        super(message);
    }
}
