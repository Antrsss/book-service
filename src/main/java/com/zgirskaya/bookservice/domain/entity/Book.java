package com.zgirskaya.bookservice.domain.entity;

import com.zgirskaya.bookservice.domain.enums.BookStatus;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import com.zgirskaya.bookservice.domain.enums.SourceFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "books", schema = "book_service")
@Getter @Setter
public class Book extends AbstractEntity {

    private String userId;

    private String title;
    private String author;
    private IsoLanguageName language;

    @Enumerated(EnumType.STRING)
    private BookStatus status;

    private SourceFormat sourceFormat;
    private String rawS3Key;        // original upload location
    private String processedS3Key;  // normalized chapter content location

    private CerfLevel cefrLevel;
    private Integer totalWords;
    private Integer uniqueLemmas;
}
