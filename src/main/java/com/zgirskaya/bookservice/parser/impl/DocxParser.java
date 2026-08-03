package com.zgirskaya.bookservice.parser.impl;

import com.zgirskaya.bookservice.parser.BaseParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class DocxParser implements BaseParser {

    @Override
    public List<ParsedChapter> parse(byte[] content) {
        try (XWPFDocument doc = new XWPFDocument(
                new ByteArrayInputStream(content))) {

            List<ParsedChapter> chapters = new ArrayList<>();
            StringBuilder current        = new StringBuilder();
            String currentTitle          = "Chapter 1";
            int order                    = 0;

            for (XWPFParagraph para : doc.getParagraphs()) {
                String style = para.getStyle();
                String text  = para.getText().strip();

                if (isHeading(style)) {
                    if (!current.isEmpty()) {
                        chapters.add(new ParsedChapter(
                                order++, currentTitle, current.toString().strip()
                        ));
                        current = new StringBuilder();
                    }
                    currentTitle = text.isEmpty()
                            ? "Chapter " + (order + 1)
                            : text;
                } else if (!text.isEmpty()) {
                    current.append(text).append("\n");
                }
            }

            // Add last chapter
            if (!current.isEmpty()) {
                chapters.add(new ParsedChapter(
                        order, currentTitle, current.toString().strip()
                ));
            }

            if (chapters.isEmpty()) {
                // No headings found — whole doc is one chapter
                String fullText = doc.getParagraphs().stream()
                        .map(XWPFParagraph::getText)
                        .reduce("", (a, b) -> a + "\n" + b)
                        .strip();
                chapters.add(new ParsedChapter(0, "Chapter 1", fullText));
            }

            return chapters;
        } catch (IOException e) {
            throw new RuntimeException("DOCX parsing failed", e);
        }
    }

    private boolean isHeading(String style) {
        if (style == null) return false;
        String lower = style.toLowerCase();
        return lower.startsWith("heading") || lower.startsWith("head");
    }
}
