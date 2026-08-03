package com.zgirskaya.bookservice.parser.impl;

import com.zgirskaya.bookservice.parser.BaseParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Slf4j
public class MobiParser implements BaseParser {

    private static final int MOBI_HEADER_SKIP = 1024;

    @Override
    public List<ParsedChapter> parse(byte[] content) {
        log.warn("MOBI parsing is limited — consider converting to EPUB first");

        try {
            int startIdx = findHtmlStart(content);
            String rawText = new String(
                    content, startIdx, content.length - startIdx,
                    StandardCharsets.UTF_8
            );

            String cleanText = Jsoup.parse(rawText).text().strip();

            if (cleanText.isEmpty()) {
                throw new RuntimeException("Could not extract text from MOBI file");
            }

            return new TxtParser().parse(cleanText.getBytes(StandardCharsets.UTF_8));

        } catch (Exception e) {
            throw new RuntimeException("MOBI parsing failed", e);
        }
    }

    private int findHtmlStart(byte[] content) {
        String marker = "<html";
        byte[] markerBytes = marker.getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < content.length - markerBytes.length; i++) {
            boolean match = true;
            for (int j = 0; j < markerBytes.length; j++) {
                byte b = content[i + j];
                // case-insensitive match
                if (Character.toLowerCase((char) b) != markerBytes[j]) {
                    match = false;
                    break;
                }
            }
            if (match) return i;
        }

        return Math.min(MOBI_HEADER_SKIP, content.length);
    }
}