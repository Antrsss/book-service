package com.zgirskaya.bookservice.parser.impl;

import com.zgirskaya.bookservice.parser.BaseParser;
import com.zgirskaya.bookservice.parser.ParsedChapter;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class TxtParser implements BaseParser {

    // Matches common chapter headings: "Chapter 1", "CHAPTER ONE", "1.", "Part II"
    private static final Pattern CHAPTER_PATTERN = Pattern.compile(
            "(?i)^(chapter\\s+[\\divxlc]+|part\\s+[\\divxlc]+|\\d+\\.?\\s*$)",
            Pattern.MULTILINE
    );

    @Override
    public List<ParsedChapter> parse(byte[] content) {
        String text = new String(content, StandardCharsets.UTF_8)
                .replace("\r\n", "\n")
                .strip();

        String[] lines = text.split("\n");
        List<ParsedChapter> chapters = new ArrayList<>();

        StringBuilder current = new StringBuilder();
        String currentTitle   = "Chapter 1";
        int order             = 0;

        for (String line : lines) {
            if (CHAPTER_PATTERN.matcher(line.strip()).matches()) {
                // Save current chapter if it has content
                if (!current.isEmpty()) {
                    chapters.add(new ParsedChapter(
                            order++, currentTitle, current.toString().strip()
                    ));
                    current = new StringBuilder();
                }
                currentTitle = line.isBlank()
                        ? "Chapter " + (order + 1)
                        : line.strip();
            } else {
                current.append(line).append("\n");
            }
        }

        // Add the last chapter
        if (!current.isEmpty()) {
            chapters.add(new ParsedChapter(
                    order, currentTitle, current.toString().strip()
            ));
        }

        // If no chapter headings were found, return as single chapter
        if (chapters.isEmpty()) {
            chapters.add(new ParsedChapter(0, "Chapter 1", text));
        }

        return chapters;
    }
}