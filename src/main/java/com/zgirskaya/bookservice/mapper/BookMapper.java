package com.zgirskaya.bookservice.mapper;

import com.zgirskaya.bookservice.domain.dto.BookResponse;
import com.zgirskaya.bookservice.domain.entity.Book;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {
    BookResponse toResponse(Book book);
}
