package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class UserNotFoundException extends RuntimeException {

    private final ResponseStatusException cause;

    public UserNotFoundException(Long id) {
        super("User not found: " + id);
        this.cause = new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
    }

    public int getStatusCode() {
        return cause.getStatusCode().value();  // SB2: getStatus() → SB3: getStatusCode()
    }

    public String getReason() {
        return cause.getReason();
    }
}
