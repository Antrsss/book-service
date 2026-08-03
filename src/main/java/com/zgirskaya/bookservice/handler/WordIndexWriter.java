package com.zgirskaya.bookservice.handler;

import com.zgirskaya.bookservice.domain.entity.Chapter;
import com.zgirskaya.bookservice.domain.entity.Word;
import com.zgirskaya.bookservice.domain.entity.WordOccurrence;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import com.zgirskaya.bookservice.pipeline.AnnotatedChapter;
import com.zgirskaya.bookservice.pipeline.AnnotatedSentence;
import com.zgirskaya.bookservice.pipeline.AnnotatedToken;
import com.zgirskaya.bookservice.repository.BookRepository;
import com.zgirskaya.bookservice.repository.ChapterRepository;
import com.zgirskaya.bookservice.repository.WordOccurrenceRepository;
import com.zgirskaya.bookservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class WordIndexWriter {

    private final WordRepository wordRepository;
    private final WordOccurrenceRepository occurrenceRepository;
    private final ChapterRepository chapterRepository;
    private final BookRepository bookRepository;

    @Transactional
    public WordIndexResult writeIndex(String bookId,
                                      List<AnnotatedChapter> chapters,
                                      List<String> chapterS3Keys,
                                      IsoLanguageName language) {
        int totalWords = 0;
        Set<String> uniqueLemmas = new HashSet<>();

        // In-memory cache for words processed during this execution
        Map<String, Word> wordCache = new HashMap<>();

        for (AnnotatedChapter annotated : chapters) {
            Chapter chapter = chapterRepository
                    .findByBookIdAndChapterOrder(bookId, annotated.order())
                    .orElseGet(() -> {
                        Chapter c = new Chapter();
                        c.setBook(bookRepository.getReferenceById(bookId));
                        c.setChapterOrder(annotated.order());
                        c.setTitle(annotated.title());
                        c.setS3Key(chapterS3Keys.get(annotated.order()));
                        return chapterRepository.save(c);
                    });

            // Collect all distinct lemmas in this chapter
            Set<String> chapterLemmas = new HashSet<>();
            for (AnnotatedSentence sentence : annotated.sentences()) {
                for (AnnotatedToken token : sentence.tokens()) {
                    chapterLemmas.add(token.lemma());
                }
            }

            // Batch fetch missing lemmas from database
            Set<String> missingLemmas = chapterLemmas.stream()
                    .filter(l -> !wordCache.containsKey(l))
                    .collect(Collectors.toSet());

            if (!missingLemmas.isEmpty()) {
                List<Word> existingWords = wordRepository.findByLemmaInAndLanguage(missingLemmas, language);
                for (Word w : existingWords) {
                    wordCache.put(w.getLemma(), w);
                }

                // Identify lemmas that don't exist in DB yet
                List<Word> newWordsToSave = new ArrayList<>();
                for (String lemma : missingLemmas) {
                    if (!wordCache.containsKey(lemma)) {
                        Word w = new Word();
                        w.setLemma(lemma);
                        w.setLanguage(language);
                        newWordsToSave.add(w);
                    }
                }

                if (!newWordsToSave.isEmpty()) {
                    List<Word> savedNewWords = wordRepository.saveAll(newWordsToSave);
                    for (Word w : savedNewWords) {
                        wordCache.put(w.getLemma(), w);
                    }
                }
            }

            // Build occurrence records efficiently using the cached Word objects
            List<WordOccurrence> occurrences = new ArrayList<>();
            for (AnnotatedSentence sentence : annotated.sentences()) {
                for (AnnotatedToken token : sentence.tokens()) {
                    Word word = wordCache.get(token.lemma());

                    uniqueLemmas.add(token.lemma());
                    totalWords++;

                    WordOccurrence occ = new WordOccurrence();
                    occ.setBook(bookRepository.getReferenceById(bookId));
                    occ.setChapter(chapter);
                    occ.setWord(word);
                    occ.setSurfaceForm(token.surfaceForm());
                    occ.setSentenceIndex(sentence.index());
                    occ.setStartOffset(token.startOffset());
                    occ.setEndOffset(token.endOffset());
                    occurrences.add(occ);
                }
            }

            // Batch insert all occurrences for the chapter
            occurrenceRepository.saveAll(occurrences);
            log.info("Indexed chapter {}: {} occurrences", annotated.order(), occurrences.size());
        }

        return new WordIndexResult(totalWords, uniqueLemmas.size());
    }
}