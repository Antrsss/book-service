package com.zgirskaya.bookservice.domain.dto;

public record ChapterContentResponse(
        String chapterId,
        Integer chapterOrder,
        String title,
        String content
) {}
