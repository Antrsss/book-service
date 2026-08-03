package com.zgirskaya.bookservice.pipeline;

public record AnnotatedToken(
        String surfaceForm,
        String lemma,
        int startOffset,
        int endOffset
) {}
