package com.zgirskaya.bookservice.pipeline;

import java.util.List;

public record AnnotatedSentence(
        int index,
        String sentence,
        List<AnnotatedToken> tokens
) {}
