package com.zgirskaya.bookservice.publisher;

import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;

import java.time.Instant;

public record BookProcessedEvent(
        String bookId,
        String userId,
        IsoLanguageName language,
        int uniqueLemmas,
        CerfLevel cerfLevel,
        Instant processedTime
) {}
