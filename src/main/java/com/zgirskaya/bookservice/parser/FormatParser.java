package com.zgirskaya.bookservice.parser;

import com.zgirskaya.bookservice.domain.enums.SourceFormat;
import com.zgirskaya.bookservice.exception.UnsupportedFormatServiceException;
import com.zgirskaya.bookservice.parser.impl.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FormatParser {

    private final EpubParser epubParser;
    private final Fb2Parser fb2Parser;
    private final TxtParser txtParser;
    private final DocxParser docxParser;
    private final MobiParser mobiParser;

    public List<ParsedChapter> parse(byte[] content, String s3Key) throws UnsupportedFormatServiceException {
        String format = detectFormat(s3Key).name();
        return switch (SourceFormat.valueOf(format)) {
            case SourceFormat.EPUB -> epubParser.parse(content);
            case SourceFormat.FB2  -> fb2Parser.parse(content);
            case SourceFormat.TXT  -> txtParser.parse(content);
            case SourceFormat.DOCX -> docxParser.parse(content);
            case SourceFormat.MOBI -> mobiParser.parse(content);
        };
    }

    private SourceFormat detectFormat(String s3Key) throws UnsupportedFormatServiceException {
        if (s3Key == null) throw new UnsupportedFormatServiceException("No file key");

        String lower = s3Key.toLowerCase();
        if (lower.endsWith(".epub")) return SourceFormat.EPUB;
        if (lower.endsWith(".fb2"))  return SourceFormat.FB2;
        if (lower.endsWith(".txt"))  return SourceFormat.TXT;
        if (lower.endsWith(".docx")) return SourceFormat.DOCX;
        if (lower.endsWith(".mobi")) return SourceFormat.MOBI;
        throw new UnsupportedFormatServiceException(
                "Unsupported format for file: " + s3Key);
    }
}
