package com.zgirskaya.bookservice.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "quotes", schema = "book_service")
@Getter
public class Quote extends AbstractEntity {

    private String userId;
    private String bookId;
    private String chapterId;

    private Integer startOffset;
    private Integer endOffset;
    private String text;
    private String note;
}
