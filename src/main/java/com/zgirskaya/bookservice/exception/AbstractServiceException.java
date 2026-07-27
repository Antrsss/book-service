package com.zgirskaya.bookservice.exception;

import org.springframework.http.HttpStatus;

public class AbstractException extends Exception {

    private final HttpStatus httpStatus;

    public AbstractException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
