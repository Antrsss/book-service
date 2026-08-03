package com.zgirskaya.bookservice.parser.impl;

import com.zgirskaya.bookservice.parser.BaseParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.domain.SpineReference;
import nl.siegmann.epublib.epub.EpubReader;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class EpubParser implements BaseParser {

    public List<ParsedChapter> parse(byte[] content) {
        try {
            Book epub = (new EpubReader()).readEpub(
                    new ByteArrayInputStream(content)
            );

            List<ParsedChapter> chapters = new ArrayList<>();
            int order = 0;
            for (SpineReference ref : epub.getSpine().getSpineReferences()) {
                Resource resource = ref.getResource();
                String html = new String(resource.getData(), StandardCharsets.UTF_8);

                // Strip HTML tags, keep clean text
                String cleanText = Jsoup.parse(html).text();
                String title = extractChapterTitle(html, order);

                chapters.add(new ParsedChapter(order++, title, cleanText));
            }
            return chapters;
        } catch (IOException e) {
            throw new RuntimeException("EPUB parsing failed", e);
        }
    }

    private String extractChapterTitle(String html, int order) {
        org.jsoup.nodes.Document doc = Jsoup.parse(html);

        for (String tag : List.of("h1", "h2", "h3", "title")) {
            org.jsoup.nodes.Element el = doc.selectFirst(tag);
            if (el != null) {
                String text = el.text().strip();
                if (!text.isEmpty()) return text;
            }
        }

        return "Chapter " + (order + 1);
    }
}
