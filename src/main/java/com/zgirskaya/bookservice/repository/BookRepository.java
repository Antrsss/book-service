package com.zgirskaya.bookservice.repository;

import com.zgirskaya.bookservice.domain.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, String> {
    Optional<Book> findByIdAndUserId(String id, String userId);
    List<Book> findBooksByUserId(String userId);
}
