package com.zgirskaya.bookservice.parser;

import java.util.List;

public interface BaseParser {
    List<ParsedChapter> parse(byte[] content);
}
