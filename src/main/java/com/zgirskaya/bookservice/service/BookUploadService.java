package com.zgirskaya.bookservice.service;

import com.zgirskaya.bookservice.domain.dto.BookResponse;
import com.zgirskaya.bookservice.domain.dto.BookUploadRequest;
import com.zgirskaya.bookservice.domain.entity.Book;
import com.zgirskaya.bookservice.domain.enums.BookStatus;
import com.zgirskaya.bookservice.domain.enums.SourceFormat;
import com.zgirskaya.bookservice.exception.UnsupportedFormatServiceException;
import com.zgirskaya.bookservice.mapper.BookMapper;
import com.zgirskaya.bookservice.publisher.BookEventPublisher;
import com.zgirskaya.bookservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookUploadService {

    private final S3Client s3Client;
    private final BookRepository bookRepository;
    private final BookEventPublisher eventPublisher;
    private final BookMapper mapper;

    @Value("${aws.s3.bucket}") private String bucket;

    @Transactional
    public BookResponse upload(MultipartFile file,
                               BookUploadRequest request,
                               String userId)
            throws UnsupportedFormatServiceException {

        SourceFormat format = detectFormat(file.getOriginalFilename());

        Book book = new Book();
        book.setUserId(userId);
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setLanguage(request.language());
        book.setSourceFormat(format);
        book.setStatus(BookStatus.UPLOADED);
        book = bookRepository.save(book);

        String s3Key = "raw/%s/%s".formatted(book.getId(),
                file.getOriginalFilename());
        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(s3Key)
                            .contentType(file.getContentType())
                            .build(),
                    RequestBody.fromBytes(file.getBytes())
            );
        } catch (IOException e) {
            throw new RuntimeException("S3 upload failed", e);
        }

        book.setRawS3Key(s3Key);
        book.setStatus(BookStatus.PROCESSING);
        bookRepository.save(book);

        eventPublisher.publishBookUploaded(book.getId(), s3Key,
                request.language(), userId);

        log.info("Book {} uploaded by user {}, processing queued", book.getId(), userId);
        return mapper.toResponse(book);
    }

    private SourceFormat detectFormat(String filename)
            throws UnsupportedFormatServiceException {

        if (filename == null)
            throw new UnsupportedFormatServiceException("No filename");

        String lower = filename.toLowerCase();
        if (lower.endsWith(".epub")) return SourceFormat.EPUB;
        if (lower.endsWith(".fb2"))  return SourceFormat.FB2;
        if (lower.endsWith(".txt"))  return SourceFormat.TXT;
        if (lower.endsWith(".docx")) return SourceFormat.DOCX;
        if (lower.endsWith(".mobi")) return SourceFormat.MOBI;

        throw new UnsupportedFormatServiceException("Unsupported format: " + filename);
    }
}
