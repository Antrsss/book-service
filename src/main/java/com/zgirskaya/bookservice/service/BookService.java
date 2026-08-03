package com.zgirskaya.bookservice.service;

import com.zgirskaya.bookservice.domain.dto.BookResponse;
import com.zgirskaya.bookservice.domain.entity.Book;
import com.zgirskaya.bookservice.exception.EntityNotFoundServiceException;
import com.zgirskaya.bookservice.mapper.BookMapper;
import com.zgirskaya.bookservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookResponse findBookById(String id, String userId) throws EntityNotFoundServiceException {
        Book book = bookRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundServiceException(
                "Book with id " + id + " not found"
        ));

        return bookMapper.toResponse(book);
    }

    public List<BookResponse> findBooksByUser(String userId) {
        return bookRepository.findBooksByUserId(userId)
                .stream()
                .map(bookMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteBook(String id, String userId) throws EntityNotFoundServiceException {
        Book book = bookRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundServiceException(
                "Book with id " + id + " not found"
        ));

        bookRepository.delete(book);
    }
}
