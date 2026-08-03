package com.zgirskaya.bookservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AbstractServiceException extends Exception {

    private final HttpStatus httpStatus;

    public AbstractServiceException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
