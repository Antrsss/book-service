package com.zgirskaya.bookservice.publisher;

import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;

import java.time.Instant;

public record BookUploadedEvent(
        String bookId,
        String s3Key,
        IsoLanguageName language,
        String userId,
        Instant uploadTime
) {}
