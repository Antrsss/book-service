package com.zgirskaya.bookservice.exception;

import org.springframework.http.HttpStatus;

public class EntityNotFoundServiceException extends AbstractServiceException {

    public EntityNotFoundServiceException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
