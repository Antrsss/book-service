package com.zgirskaya.bookservice.service;

import com.zgirskaya.bookservice.client.VocabularyServiceClient;
import com.zgirskaya.bookservice.domain.dto.*;
import com.zgirskaya.bookservice.domain.entity.Chapter;
import com.zgirskaya.bookservice.domain.entity.WordOccurrence;
import com.zgirskaya.bookservice.domain.enums.WordStatus;
import com.zgirskaya.bookservice.exception.EntityNotFoundServiceException;
import com.zgirskaya.bookservice.mapper.ChapterMapper;
import com.zgirskaya.bookservice.repository.BookRepository;
import com.zgirskaya.bookservice.repository.ChapterRepository;
import com.zgirskaya.bookservice.repository.WordOccurrenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ChapterService {

    private final S3Client s3Client;
    private final VocabularyServiceClient vocabularyClient;

    private final ChapterRepository chapterRepository;
    private final WordOccurrenceRepository occurrenceRepository;
    private final BookRepository bookRepository;
    private final ChapterMapper chapterMapper;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public List<ChapterResponse> getChapters(String bookId, String userId)
            throws EntityNotFoundServiceException {

        verifyBookOwnership(bookId, userId);

        return chapterRepository
                .findByBookIdOrderByChapterOrderAsc(bookId)
                .stream()
                .map(chapterMapper::toResponse)
                .toList();
    }

    public ChapterContentResponse getChapterContent(String bookId,
                                                    Integer chapterOrder,
                                                    String userId)
            throws EntityNotFoundServiceException {

        verifyBookOwnership(bookId, userId);

        Chapter chapter = findChapter(bookId, chapterOrder);
        String content  = fetchFromS3(chapter.getS3Key());

        return new ChapterContentResponse(
                chapter.getId(),
                chapter.getChapterOrder(),
                chapter.getTitle(),
                content
        );
    }

    public ChapterAnnotationsResponse getAnnotations(String bookId,
                                                     Integer chapterOrder,
                                                     String userId)
            throws EntityNotFoundServiceException {

        verifyBookOwnership(bookId, userId);

        Chapter chapter = findChapter(bookId, chapterOrder);

        List<WordOccurrence> occurrences = occurrenceRepository
                .findByChapterIdWithWord(
                        UUID.fromString(chapter.getId())
                );

        if (occurrences.isEmpty()) {
            return new ChapterAnnotationsResponse(
                    chapter.getId(), List.of()
            );
        }

        Set<String> wordIds = occurrences.stream()
                .map(o -> o.getWord().getId())
                .collect(Collectors.toSet());

        Map<String, WordStatus> statusMap =
                vocabularyClient.getWordStatuses(userId, wordIds);

        List<OccurrenceDto> annotations = occurrences.stream()
                .map(occ -> {
                    String wordId = occ.getWord().getId();
                    WordStatus status = statusMap.getOrDefault(wordId, WordStatus.NEW);

                    return new OccurrenceDto(
                            occ.getStartOffset(),
                            occ.getEndOffset(),
                            wordId,
                            status
                    );
                })
                .toList();

        return new ChapterAnnotationsResponse(
                chapter.getId(), annotations
        );
    }

    private void verifyBookOwnership(String bookId, String userId) throws EntityNotFoundServiceException {
        bookRepository.findByIdAndUserId(bookId,userId)
                .orElseThrow(() -> new EntityNotFoundServiceException(
                "Book with id " + bookId + " not found"
        ));
    }

    private Chapter findChapter(String bookId, Integer chapterOrder) throws EntityNotFoundServiceException {
        return chapterRepository
                .findByBookIdAndChapterOrder(bookId, chapterOrder)
                .orElseThrow(() -> new EntityNotFoundServiceException(
                        "Chapter " + chapterOrder + " not found in book " + bookId
                ));
    }

    private String fetchFromS3(String s3Key) {
        try {
            ResponseBytes<GetObjectResponse> object = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder()
                            .bucket(bucket)
                            .key(s3Key)
                            .build()
            );
            return object.asUtf8String();
        } catch (S3Exception e) {
            log.error("Failed to fetch chapter content from S3key={}", s3Key, e);
            throw new RuntimeException("Could not load chapter content", e);
        }
    }
}