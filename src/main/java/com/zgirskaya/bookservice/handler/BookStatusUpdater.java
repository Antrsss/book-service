package com.zgirskaya.bookservice.handler;

import com.zgirskaya.bookservice.domain.enums.BookStatus;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookStatusUpdater {

    private final BookRepository bookRepository;

    @Transactional
    public void setStatus(String bookId, BookStatus status) {
        bookRepository.findById(bookId)
                .ifPresentOrElse(
                        book -> {
                            book.setStatus(status);
                            bookRepository.save(book);
                            log.info("Book {} status → {}", bookId, status);
                        },
                        () -> log.warn("Book {} not found for status update", bookId)
                );
    }

    @Transactional
    public void setReadyWithStats(String bookId, String cefrLevel,
                                  int totalWords, int uniqueLemmas) {

        bookRepository.findById(bookId)
                .ifPresentOrElse(
                        book -> {
                            book.setStatus(BookStatus.READY);
                            book.setCefrLevel(CerfLevel.valueOf(cefrLevel));
                            book.setTotalWords(totalWords);
                            book.setUniqueLemmas(uniqueLemmas);
                            bookRepository.save(book);
                            log.info("Book {} → READY, CEFR={}, words={}, lemmas={}",
                                    bookId, cefrLevel, totalWords, uniqueLemmas);
                        },
                        () -> log.warn("Book {} not found for ready update", bookId)
                );
    }
}
