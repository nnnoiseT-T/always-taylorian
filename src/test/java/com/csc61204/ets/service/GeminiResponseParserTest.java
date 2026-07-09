package com.csc61204.ets.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeminiResponseParserTest {

    @Test
    void extractText_readsEscapedJsonString() {
        String body = """
                {"candidates":[{"content":{"parts":[{"text":"Hello\\nWorld"}]}}]}
                """;

        assertEquals("Hello\nWorld", GeminiResponseParser.extractText(body));
    }

    @Test
    void extractText_withNoTextMarker_returnsFallbackMessage() {
        assertTrue(GeminiResponseParser.extractText("{}").contains("no text content was found"));
    }

    @Test
    void extractFinishReason_readsReasonField() {
        String body = """
                {"candidates":[{"finishReason":"MAX_TOKENS"}]}
                """;

        assertEquals("MAX_TOKENS", GeminiResponseParser.extractFinishReason(body));
    }

    @Test
    void extractFinishReason_withMissingField_returnsNull() {
        assertNull(GeminiResponseParser.extractFinishReason("{}"));
    }

    @ParameterizedTest
    @CsvSource({
            "line with matches keyword, true",
            "normal alumni advice line, false"
    })
    void cleanModelOutput_filtersDraftingLines(String line, boolean filtered) {
        String cleaned = GeminiResponseParser.cleanModelOutput(line + "\nKept line");

        if (filtered) {
            assertTrue(cleaned.contains("Kept line"));
            assertTrue(!cleaned.toLowerCase().contains("matches") || cleaned.lines().count() == 1);
        } else {
            assertTrue(cleaned.contains(line));
        }
    }

    @Test
    void escapeJson_escapesQuotesAndNewlines() {
        String escaped = GeminiResponseParser.escapeJson("Say \"hi\"\n");

        assertAll(
                () -> assertTrue(escaped.contains("\\\"")),
                () -> assertTrue(escaped.contains("\\n"))
        );
    }

    @Test
    void parseJsonString_decodesUnicodeEscape() {
        GeminiResponseParser.JsonStringParseResult result =
                GeminiResponseParser.parseJsonString("\"\\u0041\"", 1);

        assertEquals("A", result.value());
    }
}
