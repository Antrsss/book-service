package com.zgirskaya.bookservice.publisher;

import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookEventPublisher {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.book-processing-queue-url}")
    private String bookProcessingQueueUrl;

    @Value("${aws.sqs.book-events-queue-url}")
    private String bookEventsQueueUrl;

    // → triggers the processor Lambda
    public void publishBookUploaded(String bookId, String s3Key,
                                    IsoLanguageName language, String userId) {

        var event = new BookUploadedEvent(bookId, s3Key, language,
                userId, Instant.now());

        sendToQueue(bookProcessingQueueUrl, event, BookEventType.BOOK_UPLOADED);
    }

    // → consumed by VocabularyService, SRSService (via EventBridge fan-out)
    public void publishBookProcessed(String bookId, String userId,
                                     IsoLanguageName language, int uniqueLemmas,
                                     CerfLevel cefrLevel) {

        var event = new BookProcessedEvent(bookId, userId, language,
                uniqueLemmas, cefrLevel, Instant.now());

        sendToQueue(bookEventsQueueUrl, event, BookEventType.BOOK_PROCESSED);
    }

    private void sendToQueue(String queueUrl, Object event, BookEventType type) {
        try {
            String body = objectMapper.writeValueAsString(event);
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .messageAttributes(Map.of(
                            "eventType", MessageAttributeValue.builder()
                                    .dataType("String")
                                    .stringValue(type.name())
                                    .build()
                    ))
                    .build());
            log.info("Published {} event for book {}", type, event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize event", e);
        }
    }
}
