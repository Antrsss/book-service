package com.zgirskaya.bookservice.estimator;

import com.zgirskaya.bookservice.domain.enums.CerfLevel;
import com.zgirskaya.bookservice.pipeline.AnnotatedChapter;
import com.zgirskaya.bookservice.pipeline.AnnotatedSentence;
import com.zgirskaya.bookservice.pipeline.AnnotatedToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CefrEstimator {

    // Word frequency lists per language, loaded from classpath
    // (sourced from Wiktionary frequency data or SUBTLEX)
    private final FrequencyListLoader frequencyLoader;

    public CerfLevel estimate(List<AnnotatedChapter> chapters, String language) {
        Map<String, Integer> freqList = frequencyLoader.load(language);

        Set<String> allLemmas = new HashSet<>();
        int totalTokens = 0;
        int outOfTop3000 = 0;
        int outOfTop5000 = 0;
        double totalSentenceLength = 0;
        int sentenceCount = 0;

        for (AnnotatedChapter chapter : chapters) {
            for (AnnotatedSentence sentence : chapter.sentences()) {
                sentenceCount++;
                List<AnnotatedToken> contentWords = sentence.tokens().stream()
                        .toList();

                totalTokens += contentWords.size();
                totalSentenceLength += contentWords.size();

                for (AnnotatedToken token : contentWords) {
                    allLemmas.add(token.lemma());
                    int rank = freqList.getOrDefault(token.lemma(), Integer.MAX_VALUE);
                    if (rank > 3000) outOfTop3000++;
                    if (rank > 5000) outOfTop5000++;
                }
            }
        }

        if (totalTokens == 0) return CerfLevel.A1;

        double rareWordRatio3000 = (double) outOfTop3000 / totalTokens;
        double rareWordRatio5000 = (double) outOfTop5000 / totalTokens;
        double avgSentenceLength = totalSentenceLength / sentenceCount;
        double typeTokenRatio = (double) allLemmas.size() / totalTokens;

        // Scoring — calibrated heuristic, not ML model
        // Document this methodology in the thesis
        double score = (rareWordRatio3000 * 40)
                + (rareWordRatio5000 * 30)
                + (normalizedSentenceScore(avgSentenceLength) * 20)
                + (typeTokenRatio * 10);

        return scoreToCefr(score);
    }

    private CerfLevel scoreToCefr(double score) {
        if (score < 15) return CerfLevel.A1;
        if (score < 25) return CerfLevel.A2;
        if (score < 38) return CerfLevel.B1;
        if (score < 52) return CerfLevel.B2;
        if (score < 68) return CerfLevel.C1;
        return CerfLevel.C2;
    }

    private double normalizedSentenceScore(double avgLen) {
        // avg sentence length 5–8 = A level; 15–20 = C level
        return Math.min(100, (avgLen / 20.0) * 100);
    }
}
