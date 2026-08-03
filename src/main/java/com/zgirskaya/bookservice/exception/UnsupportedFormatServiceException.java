package com.zgirskaya.bookservice.exception;

import org.springframework.http.HttpStatus;

public class UnsupportedFormatServiceException extends AbstractServiceException {

   public UnsupportedFormatServiceException(String message) {
        super(message, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }
}
