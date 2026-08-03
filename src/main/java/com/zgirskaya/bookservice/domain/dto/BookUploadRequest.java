package com.zgirskaya.bookservice.domain.dto;

import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;

public record BookUploadRequest(
        String title,
        String author,
        IsoLanguageName language
) {}
