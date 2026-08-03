package com.zgirskaya.bookservice.domain.dto;

import com.zgirskaya.bookservice.domain.enums.BookStatus;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.SourceFormat;

import java.time.Instant;

public record BookResponse(
        String id,
        String title,
        String author,
        String language,
        BookStatus status,
        SourceFormat sourceFormat,
        CerfLevel cefrLevel,
        Integer totalWords,
        Integer uniqueLemmas,
        Instant createdAt,
        Instant updatedAt
) {}
