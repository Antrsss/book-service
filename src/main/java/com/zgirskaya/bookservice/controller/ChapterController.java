package com.zgirskaya.bookservice.controller;

import com.zgirskaya.bookservice.domain.dto.ChapterAnnotationsResponse;
import com.zgirskaya.bookservice.domain.dto.ChapterContentResponse;
import com.zgirskaya.bookservice.domain.dto.ChapterResponse;
import com.zgirskaya.bookservice.exception.EntityNotFoundServiceException;
import com.zgirskaya.bookservice.service.ChapterService;
import org.springframework.security.oauth2.jwt.Jwt;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books/{bookId}/chapters")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping
    public List<ChapterResponse> getChapters(
            @PathVariable String bookId,
            @AuthenticationPrincipal Jwt jwt) throws EntityNotFoundServiceException {

        return chapterService.getChapters(bookId, jwt.getSubject());
    }

    @GetMapping("/{chapterOrder}/content")
    public ChapterContentResponse getContent(
            @PathVariable String bookId,
            @PathVariable Integer chapterOrder,
            @AuthenticationPrincipal Jwt jwt) throws EntityNotFoundServiceException {

        return chapterService.getChapterContent(bookId, chapterOrder,
                jwt.getSubject());
    }

    @GetMapping("/{chapterOrder}/annotations")
    public ChapterAnnotationsResponse getAnnotations(
            @PathVariable String bookId,
            @PathVariable Integer chapterOrder,
            @AuthenticationPrincipal Jwt jwt) throws EntityNotFoundServiceException {

        return chapterService.getAnnotations(bookId, chapterOrder,
                jwt.getSubject());
    }
}
