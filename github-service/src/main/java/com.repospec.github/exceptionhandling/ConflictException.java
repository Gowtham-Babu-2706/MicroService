package com.repospec.github.exceptionhandling;

public class ConflictException extends RuntimeException{
    public ConflictException(String message) {
        super(message);
    }
}
