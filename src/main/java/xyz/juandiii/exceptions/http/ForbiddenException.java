package xyz.juandiii.exceptions.http;

import org.springframework.http.HttpStatus;

import java.util.Collections;

public class ForbiddenException extends RequestException {

    public ForbiddenException() {
        this("Forbidden");
    }

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN.value(), Collections.emptyList());
    }
}
