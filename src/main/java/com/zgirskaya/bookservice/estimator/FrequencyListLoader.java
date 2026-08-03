package com.zgirskaya.bookservice.estimator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class FrequencyListLoader {

    // Cache — load each language list once
    private final Map<String, Map<String, Integer>> cache = new ConcurrentHashMap<>();

    public Map<String, Integer> load(String language) {
        return cache.computeIfAbsent(language, this::loadFromClasspath);
    }

    private Map<String, Integer> loadFromClasspath(String language) {
        String path = "frequency/" + language + ".txt";
        Map<String, Integer> freqMap = new HashMap<>();

        // Fallback loading strategy for Lambda container environment
        java.io.InputStream is = FrequencyListLoader.class.getClassLoader().getResourceAsStream(path);
        if (is == null) {
            is = FrequencyListLoader.class.getResourceAsStream("/" + path);
        }

        if (is == null) {
            log.warn("No frequency list found for language '{}' at path '{}'", language, path);
            return freqMap;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            int rank = 1;
            while ((line = reader.readLine()) != null) {
                String word = line.strip().toLowerCase();
                if (!word.isEmpty()) {
                    freqMap.put(word, rank++);
                }
            }
            log.info("Loaded frequency list for '{}': {} words", language, freqMap.size());
        } catch (Exception e) {
            log.error("Failed to parse frequency list for '{}'", language, e);
        }

        return freqMap;
    }
}
