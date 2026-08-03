package com.zgirskaya.bookservice.repository;

import com.zgirskaya.bookservice.domain.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChapterRepository extends JpaRepository<Chapter, String> {
    List<Chapter> findByBookIdOrderByChapterOrderAsc(String bookId);
    Optional<Chapter> findByBookIdAndChapterOrder(String bookId, Integer chapterOrder);
}
