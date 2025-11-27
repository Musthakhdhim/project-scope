package org.example.exception;

public class IncompleteScopeException extends RuntimeException{
    public IncompleteScopeException(String message) {
        super(message);
    }
}
