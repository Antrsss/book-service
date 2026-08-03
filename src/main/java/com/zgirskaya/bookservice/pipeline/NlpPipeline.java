package com.zgirskaya.bookservice.pipeline;

import com.zgirskaya.bookservice.parser.ParsedChapter;
import lombok.extern.slf4j.Slf4j;
import opennlp.tools.lemmatizer.DictionaryLemmatizer;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class NlpPipeline {

    private final Map<String, TokenizerME> tokenizers = new ConcurrentHashMap<>();
    private final Map<String, POSTaggerME> posTaggers = new ConcurrentHashMap<>();
    private final Map<String, DictionaryLemmatizer> lemmatizers = new ConcurrentHashMap<>();
    private final Map<String, SentenceDetectorME> sentDetectors = new ConcurrentHashMap<>();

    public AnnotatedChapter annotate(ParsedChapter chapter, String language) {
        // Ensure language code is lowercase for filename matching (e.g. "EN" -> "en")
        String langCode = language.toLowerCase();

        TokenizerME tokenizer = getTokenizer(langCode);
        POSTaggerME posTagger = getPosTagger(langCode);
        DictionaryLemmatizer lemmatizer = getLemmatizer(langCode);

        List<AnnotatedSentence> sentences = new ArrayList<>();
        String[] sentenceTexts = splitSentences(chapter.text(), langCode);
        int charOffset = 0;

        for (int si = 0; si < sentenceTexts.length; si++) {
            String sentence = sentenceTexts[si];
            String[] tokens = tokenizer.tokenize(sentence);
            Span[] spans = tokenizer.tokenizePos(sentence);
            String[] posTags = posTagger.tag(tokens);
            String[] lemmas = lemmatizer.lemmatize(tokens, posTags);

            List<AnnotatedToken> annotatedTokens = new ArrayList<>();
            for (int ti = 0; ti < tokens.length; ti++) {
                String lemma = lemmas[ti].equals("O")
                        ? tokens[ti].toLowerCase()
                        : lemmas[ti].toLowerCase();

                annotatedTokens.add(new AnnotatedToken(
                        tokens[ti],
                        lemma,
                        charOffset + spans[ti].getStart(),
                        charOffset + spans[ti].getEnd()
                ));
            }

            sentences.add(new AnnotatedSentence(si, sentence, annotatedTokens));
            charOffset += sentence.length() + 1;
        }

        return new AnnotatedChapter(
                chapter.order(),
                chapter.title(),
                chapter.text(),
                sentences
        );
    }

    private TokenizerME getTokenizer(String language) {
        String lang = language.toLowerCase();
        return tokenizers.computeIfAbsent(lang, key -> {
            String resourcePath = "nlp/" + key + "-token.bin";
            try (InputStream is = getResourceStream(resourcePath)) {
                return new TokenizerME(new TokenizerModel(is));
            } catch (Exception e) {
                throw new RuntimeException("Failed to load tokenizer model for path: " + resourcePath, e);
            }
        });
    }

    private POSTaggerME getPosTagger(String language) {
        String lang = language.toLowerCase();
        return posTaggers.computeIfAbsent(lang, key -> {
            String resourcePath = "nlp/" + key + "-pos-maxent.bin";
            try (InputStream is = getResourceStream(resourcePath)) {
                return new POSTaggerME(new POSModel(is));
            } catch (Exception e) {
                throw new RuntimeException("Failed to load POS model for path: " + resourcePath, e);
            }
        });
    }

    private DictionaryLemmatizer getLemmatizer(String language) {
        String lang = language.toLowerCase();
        return lemmatizers.computeIfAbsent(lang, key -> {
            String resourcePath = "nlp/" + key + "-lemmatizer.dict";
            try (InputStream is = getResourceStream(resourcePath)) {
                return new DictionaryLemmatizer(is);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load lemmatizer dict for path: " + resourcePath, e);
            }
        });
    }

    private String[] splitSentences(String text, String language) {
        String lang = language.toLowerCase();
        SentenceDetectorME detector = sentDetectors.computeIfAbsent(lang, key -> {
            String resourcePath = "nlp/" + key + "-sent.bin";
            try (InputStream is = getResourceStream(resourcePath)) {
                return new SentenceDetectorME(new SentenceModel(is));
            } catch (Exception e) {
                log.warn("No sentence model for '{}' at path '{}', falling back to newline split", key, resourcePath);
                return null;
            }
        });

        if (detector == null) {
            return text.split("\\r?\\n");
        }

        return detector.sentDetect(text);
    }

    private InputStream getResourceStream(String resourcePath) throws IOException {
        InputStream is = NlpPipeline.class.getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            // Fallback attempt with leading slash
            is = NlpPipeline.class.getResourceAsStream("/" + resourcePath);
        }
        if (is == null) {
            throw new IOException("Resource file not found on classpath: " + resourcePath);
        }
        return is;
    }
}