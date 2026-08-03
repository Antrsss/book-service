package com.zgirskaya.bookservice.mapper;

import com.zgirskaya.bookservice.domain.dto.ChapterResponse;
import com.zgirskaya.bookservice.domain.entity.Chapter;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChapterMapper {
    ChapterResponse toResponse(Chapter chapter);
}
