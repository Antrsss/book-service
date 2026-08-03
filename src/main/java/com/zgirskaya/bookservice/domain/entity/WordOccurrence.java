package com.zgirskaya.bookservice.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "word_occurrences", schema = "book_service",
        indexes = {
                @Index(name = "idx_chapter_occurrences", columnList = "chapter_id"),
                @Index(name = "idx_word_occurrences", columnList = "word_id")
        }
)
@Getter @Setter
public class WordOccurrence extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id")
    private Word word;

    private String surfaceForm;
    private Integer sentenceIndex;
    private Integer startOffset;
    private Integer endOffset;
}
