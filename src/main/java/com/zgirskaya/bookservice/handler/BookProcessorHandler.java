package com.zgirskaya.bookservice.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.zgirskaya.bookservice.BookServiceApplication;
import com.zgirskaya.bookservice.domain.enums.BookStatus;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.estimator.CefrEstimator;
import com.zgirskaya.bookservice.exception.UnsupportedFormatServiceException;
import com.zgirskaya.bookservice.parser.FormatParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import com.zgirskaya.bookservice.pipeline.AnnotatedChapter;
import com.zgirskaya.bookservice.pipeline.NlpPipeline;
import com.zgirskaya.bookservice.publisher.BookEventPublisher;
import com.zgirskaya.bookservice.publisher.BookUploadedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class BookProcessorHandler implements RequestHandler<SQSEvent, Void> {

    private static ConfigurableApplicationContext applicationContext;

    @Autowired private S3Client s3Client;
    @Autowired private FormatParser formatParser;
    @Autowired private NlpPipeline nlpPipeline;
    @Autowired private CefrEstimator cefrEstimator;
    @Autowired private WordIndexWriter wordIndexWriter;
    @Autowired private BookStatusUpdater statusUpdater;
    @Autowired private BookEventPublisher eventPublisher;
    @Autowired private ObjectMapper objectMapper;

    @Value("${aws.s3.bucket}")
    private String bucket;

    // Keep empty constructor for AWS Lambda (does not trigger Spring context start)
    public BookProcessorHandler() {
    }

    private synchronized void initSpringContext() {
        if (applicationContext == null) {
            log.info("Bootstrapping Spring Context inside AWS Lambda handleRequest...");
            applicationContext = new SpringApplicationBuilder(BookServiceApplication.class)
                    .web(WebApplicationType.NONE) // Disables Tomcat
                    .run();
            log.info("Spring Context started successfully!");
        }
        // Autowire dependencies into this handler instance
        applicationContext.getAutowireCapableBeanFactory().autowireBean(this);
    }

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        // Lazy initialize Spring during request execution where full timeout applies
        initSpringContext();

        if (event == null || event.getRecords() == null) {
            log.warn("Received empty or null SQS event.");
            return null;
        }

        log.info("Processing {} SQS record(s)...", event.getRecords().size());

        for (SQSMessage message : event.getRecords()) {
            try {
                processMessage(message);
            } catch (Exception e) {
                log.error("Failed to process message {}: {}",
                        message.getMessageId(), e.getMessage(), e);
                throw new RuntimeException("Processing failed", e);
            }
        }
        return null;
    }

    private void processMessage(SQSMessage message) throws UnsupportedFormatServiceException {
        BookUploadedEvent event = parseEvent(message.getBody());
        log.info("Processing book {}", event.bookId());

        statusUpdater.setStatus(event.bookId(), BookStatus.PROCESSING);

        byte[] rawContent = downloadFromS3(event.s3Key());

        List<ParsedChapter> chapters = formatParser.parse(
                rawContent, event.s3Key()
        );

        List<AnnotatedChapter> annotated = chapters.stream()
                .map(ch -> nlpPipeline.annotate(ch, event.language().name()))
                .toList();

        String cefrLevel = cefrEstimator.estimate(annotated, event.language().name()).name();

        List<String> chapterS3Keys = uploadProcessedChapters(
                event.bookId(), annotated
        );

        WordIndexResult indexResult = wordIndexWriter.writeIndex(
                event.bookId(), annotated, chapterS3Keys, event.language()
        );

        statusUpdater.setReadyWithStats(
                event.bookId(), cefrLevel,
                indexResult.totalWords(), indexResult.uniqueLemmas()
        );

        eventPublisher.publishBookProcessed(
                event.bookId(), event.userId(), event.language(),
                indexResult.uniqueLemmas(), CerfLevel.valueOf(cefrLevel)
        );

        log.info("Book {} processed successfully. CEFR: {}, unique lemmas: {}",
                event.bookId(), cefrLevel, indexResult.uniqueLemmas());
    }

    private BookUploadedEvent parseEvent(String body) {
        try {
            return objectMapper.readValue(body, BookUploadedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize SQS message", e);
        }
    }

    private List<String> uploadProcessedChapters(String bookId,
                                                 List<AnnotatedChapter> chapters) {
        List<String> keys = new ArrayList<>();
        for (AnnotatedChapter chapter : chapters) {
            try {
                String json = objectMapper.writeValueAsString(chapter);
                String key  = "processed/%s/chapter_%d.json"
                        .formatted(bookId, chapter.order());

                s3Client.putObject(
                        PutObjectRequest.builder()
                                .bucket(bucket)
                                .key(key)
                                .contentType("application/json")
                                .build(),
                        RequestBody.fromString(json)
                );
                keys.add(key);
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize chapter", e);
            }
        }
        return keys;
    }

    private byte[] downloadFromS3(String s3Key) {
        return s3Client.getObjectAsBytes(
                GetObjectRequest.builder().bucket(bucket).key(s3Key).build()
        ).asByteArray();
    }
}