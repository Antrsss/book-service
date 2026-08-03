package com.zgirskaya.bookservice.handler;

public record WordIndexResult(
        int totalWords,
        int uniqueLemmas
) {}
