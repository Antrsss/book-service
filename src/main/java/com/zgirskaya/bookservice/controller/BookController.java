package com.zgirskaya.bookservice.controller;

import com.zgirskaya.bookservice.domain.dto.BookResponse;
import com.zgirskaya.bookservice.domain.dto.BookUploadRequest;
import com.zgirskaya.bookservice.exception.EntityNotFoundServiceException;
import com.zgirskaya.bookservice.exception.UnsupportedFormatServiceException;
import com.zgirskaya.bookservice.service.BookService;
import com.zgirskaya.bookservice.service.BookUploadService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookUploadService uploadService;
    private final BookService bookService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @RequestBody(
            content = @Content(
                    encoding = @Encoding(name = "metadata", contentType = MediaType.APPLICATION_JSON_VALUE)
            )
    )
    public BookResponse upload(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") BookUploadRequest request,
            @AuthenticationPrincipal Jwt jwt) throws UnsupportedFormatServiceException {

        String userId = jwt.getSubject();
        return uploadService.upload(file, request, userId);
    }

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable String id,
                                @AuthenticationPrincipal Jwt jwt) throws EntityNotFoundServiceException {

        return bookService.findBookById(id, jwt.getSubject());
    }

    @GetMapping
    public List<BookResponse> getUserBooks(@AuthenticationPrincipal Jwt jwt) {
        return bookService.findBooksByUser(jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable String id,
                           @AuthenticationPrincipal Jwt jwt)
            throws EntityNotFoundServiceException {

        bookService.deleteBook(id, jwt.getSubject());
    }
}
