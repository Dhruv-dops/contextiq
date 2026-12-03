package com.contextiq.user;

public class EmailAlreadyExistException extends RuntimeException{
    public EmailAlreadyExistException(String email) {
        super("Email already exists: " + email);
    }
}
