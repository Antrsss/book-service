package com.zgirskaya.bookservice.domain.entity;

import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "words", schema = "book_service",
        uniqueConstraints = @UniqueConstraint(columnNames = {"lemma", "language"}))
@Getter @Setter
public class Word extends AbstractEntity {

    private String lemma;

    @Enumerated(EnumType.STRING)
    private IsoLanguageName language;

    @Column(name = "frequency_rank")
    private Integer frequencyRank;
}
