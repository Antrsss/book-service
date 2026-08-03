package com.zgirskaya.bookservice.client;

import com.zgirskaya.bookservice.domain.enums.WordStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class VocabularyServiceClient {

    // TODO: replace with real WebClient call to VocabularyService
    // GET /vocabulary/statuses?userId={userId}&wordIds={...}
    public Map<String, WordStatus> getWordStatuses(String userId, Set<String> wordIds) {
        // returns wordId -> status ("NEW" / "LEARNING" / "KNOWN")
        // stub returns NEW for everything until VocabularyService is built
        return wordIds.stream()
                .collect(Collectors.toMap(id -> userId, id -> WordStatus.NEW));
    }
}
