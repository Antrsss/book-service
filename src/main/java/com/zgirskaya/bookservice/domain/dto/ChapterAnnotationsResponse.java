package com.zgirskaya.bookservice.domain.dto;

import java.util.List;

public record ChapterAnnotationsResponse(
        String chapterId,
        List<OccurrenceDto> occurrenceDtoList
) {}
