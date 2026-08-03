package com.zgirskaya.bookservice.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "bookmarks", schema = "book_service")
@Getter
public class Bookmark extends AbstractEntity {

    private String user_id;
    private String book_id;
    private String chapter_id;
    private Integer sentenceIndex;
}
