package com.repospec.auth.exception;

public class TokenMissingException extends RuntimeException{
    public TokenMissingException(String message) {
        super(message);
    }
}
