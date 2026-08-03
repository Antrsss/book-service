package com.zgirskaya.bookservice.pipeline;

import java.util.List;

public record AnnotatedChapter(
        int order,
        String title,
        String text,
        List<AnnotatedSentence> sentences
) {}
