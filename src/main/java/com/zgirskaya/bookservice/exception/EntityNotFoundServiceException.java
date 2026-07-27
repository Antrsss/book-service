package com.zgirskaya.bookservice.exception;

import org.springframework.http.HttpStatus;

public class EntityNotFoundException extends AbstractException {

    public EntityNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
