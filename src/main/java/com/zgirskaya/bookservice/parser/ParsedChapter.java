package com.zgirskaya.bookservice.parser;

public record ParsedChapter(
        int order,
        String title,
        String text
) {}
