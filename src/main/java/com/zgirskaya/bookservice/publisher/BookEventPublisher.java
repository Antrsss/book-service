package com.zgirskaya.bookservice.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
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

    private void sendToQueue(String queueUrl, Object event, BookEventType type) {
        String body;
        try {
            body = objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            log.error("Failed to serialize {} event object: {}", type, e.getMessage(), e);
            throw new RuntimeException("Failed to serialize event", e);
        }

        try {
            // Extract pure queue name from full URL (e.g., "bookapp-book-events")
            String cleanUrl = queueUrl.trim();
            String queueName = cleanUrl.substring(cleanUrl.lastIndexOf('/') + 1);

            // Fetch the canonical SQS endpoint directly from AWS
            String resolvedUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder()
                    .queueName(queueName)
                    .build()).queueUrl();

            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(resolvedUrl)
                    .messageBody(body)
                    .messageAttributes(Map.of(
                            "eventType", MessageAttributeValue.builder()
                                    .dataType("String")
                                    .stringValue(type.name())
                                    .build()
                    ))
                    .build());

            log.info("Successfully published {} event for book to SQS queue {}: {}", type, resolvedUrl, body);
        } catch (Exception e) {
            log.error("Failed to send SQS message to {}: {}", queueUrl, e.getMessage(), e);
            throw new RuntimeException("Failed to send SQS event", e);
        }
    }
}