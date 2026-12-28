package com.divjazz.recommendic.global.exception;

public class AuthorizationException extends RuntimeException{
    public static final String DEFAULT_MESSAGE = "You are not authorized to access or modify this resource";

    public AuthorizationException(String message) {
        super(message);
    }
    public AuthorizationException() {
        super(DEFAULT_MESSAGE);
    }
}
