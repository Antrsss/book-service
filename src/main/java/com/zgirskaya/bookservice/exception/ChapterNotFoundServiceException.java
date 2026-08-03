package com.zgirskaya.bookservice.exception;

import org.springframework.http.HttpStatus;

public class ChapterNotFoundServiceException extends AbstractServiceException{

    public ChapterNotFoundServiceException(String bookId, Integer chapterOrder) {
        super(String.format("Book with id = %s and chapter order = %d not found", bookId, chapterOrder),
                HttpStatus.NOT_FOUND);
    }
}
