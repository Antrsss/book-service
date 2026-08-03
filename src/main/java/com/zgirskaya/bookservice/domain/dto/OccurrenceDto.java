package com.zgirskaya.bookservice.domain.dto;

import com.zgirskaya.bookservice.domain.enums.WordStatus;

public record OccurrenceDto(
        Integer startOffset,
        Integer endOffset,
        String wordId,
        WordStatus status
) {}
