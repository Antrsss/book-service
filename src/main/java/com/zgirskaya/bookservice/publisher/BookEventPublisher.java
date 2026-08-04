package com.zgirskaya.bookservice.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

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

    public void publishBookUploaded(String bookId, String s3Key,
                                    IsoLanguageName language, String userId) {
        var event = new BookUploadedEvent(bookId, s3Key, language, userId, Instant.now());
        sendToQueue(bookProcessingQueueUrl, event, BookEventType.BOOK_UPLOADED);
    }

    public void publishBookProcessed(String bookId, String userId,
                                     IsoLanguageName language, int uniqueLemmas,
                                     CerfLevel cefrLevel) {
        var event = new BookProcessedEvent(bookId, userId, language, uniqueLemmas, cefrLevel, Instant.now());
        sendToQueue(bookEventsQueueUrl, event, BookEventType.BOOK_PROCESSED);
    }

    private void sendToQueue(String rawQueueUrl, Object event, BookEventType type) {
        String targetUrl = rawQueueUrl != null ? rawQueueUrl.trim() : "";
        String body;

        try {
            body = objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            log.error("Failed to serialize {} event object: {}", type, e.getMessage(), e);
            throw new RuntimeException("Failed to serialize event", e);
        }

        try {
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(targetUrl)
                    .messageBody(body)
                    .messageAttributes(Map.of(
                            "eventType", MessageAttributeValue.builder()
                                    .dataType("String")
                                    .stringValue(type.name())
                                    .build()
                    ))
                    .build();

            sqsClient.sendMessage(request);
            log.info("Successfully published {} event for book to SQS queue {}: {}", type, targetUrl, body);
        } catch (Exception e) {
            log.error("Failed to send SQS message to {}: {}", targetUrl, e.getMessage(), e);
            throw new RuntimeException("Failed to send SQS event", e);
        }
    }
}