package com.zgirskaya.bookservice.parser.impl;

import com.zgirskaya.bookservice.parser.BaseParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Fb2Parser implements BaseParser {

    @Override
    public List<ParsedChapter> parse(byte[] content) {
        Document doc = Jsoup.parse(
                new String(content, java.nio.charset.StandardCharsets.UTF_8),
                "", Parser.xmlParser()
        );

        List<ParsedChapter> chapters = new ArrayList<>();
        Elements sections = doc.select("body > section");

        if (sections.isEmpty()) {
            // No sections — treat whole body as one chapter
            String text = doc.select("body").text();
            chapters.add(new ParsedChapter(0, "Chapter 1", text));
            return chapters;
        }

        int order = 0;
        for (Element section : sections) {
            String title = extractTitle(section, order);
            // Remove title element from text so it doesn't repeat
            Element titleEl = section.selectFirst("title");
            if (titleEl != null) titleEl.remove();
            String text = section.text().strip();

            if (!text.isEmpty()) {
                chapters.add(new ParsedChapter(order++, title, text));
            }
        }

        return chapters;
    }

    private String extractTitle(Element section, int order) {
        Element titleEl = section.selectFirst("title");
        if (titleEl != null) {
            String text = titleEl.text().strip();
            if (!text.isEmpty()) return text;
        }
        return "Chapter " + (order + 1);
    }
}
