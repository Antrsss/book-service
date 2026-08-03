package com.zgirskaya.bookservice.repository;

import com.zgirskaya.bookservice.domain.entity.WordOccurrence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WordOccurrenceRepository extends JpaRepository<WordOccurrence, String> {

    @Query("""
            SELECT wo FROM WordOccurrence wo
            JOIN FETCH wo.word
            WHERE wo.chapter.id = :chapterId
            ORDER BY wo.startOffset ASC
            """)
    List<WordOccurrence> findByChapterIdWithWord(@Param("chapterId") UUID chapterId);
}
