package com.zgirskaya.bookservice.domain.dto;

public record ChapterResponse(
        String id,
        Integer chapterOrder,
        String title,
        Integer wordCount
) {}
