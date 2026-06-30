package com.csc61204.ets.service;

import java.util.ArrayList;
import java.util.List;

/** Parses Gemini JSON response bodies without external JSON libraries. */
final class GeminiResponseParser {

    private GeminiResponseParser() {
    }

    static String extractText(String responseBody) {
        String marker = "\"text\":";
        List<String> segments = new ArrayList<>();
        int searchFrom = 0;

        while (searchFrom < responseBody.length()) {
            int markerIndex = responseBody.indexOf(marker, searchFrom);
            if (markerIndex < 0) {
                break;
            }

            int startQuote = responseBody.indexOf('"', markerIndex + marker.length());
            if (startQuote < 0) {
                break;
            }

            JsonStringParseResult parseResult = parseJsonString(responseBody, startQuote + 1);
            if (!parseResult.value.isBlank()) {
                segments.add(parseResult.value.trim());
            }
            searchFrom = Math.max(parseResult.nextIndex, startQuote + 1);
        }

        if (segments.isEmpty()) {
            return "Gemini returned a response, but no text content was found.";
        }
        return cleanModelOutput(String.join("\n\n", segments)).trim();
    }

    static String extractFinishReason(String responseBody) {
        String marker = "\"finishReason\":";
        int markerIndex = responseBody.indexOf(marker);
        if (markerIndex < 0) {
            return null;
        }
        int startQuote = responseBody.indexOf('"', markerIndex + marker.length());
        if (startQuote < 0) {
            return null;
        }
        JsonStringParseResult parseResult = parseJsonString(responseBody, startQuote + 1);
        return parseResult.value.isBlank() ? null : parseResult.value;
    }

    static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    static String cleanModelOutput(String text) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : text.split("\\R")) {
            String lower = line.toLowerCase();
            if (lower.contains("matches")
                    || lower.contains("mapping")
                    || lower.contains("draft the response")
                    || lower.contains("step ")
                    || line.contains("->")
                    || line.contains("-u003e")) {
                continue;
            }
            cleaned.append(line).append("\n");
        }
        String result = cleaned.toString().trim();
        return result.isBlank() ? text.trim() : result;
    }

    static JsonStringParseResult parseJsonString(String source, int startIndex) {
        StringBuilder builder = new StringBuilder();
        boolean escaping = false;
        int index = startIndex;
        while (index < source.length()) {
            char current = source.charAt(index);
            if (escaping) {
                switch (current) {
                    case 'n' -> builder.append('\n');
                    case 't' -> builder.append('\t');
                    case 'r' -> builder.append('\r');
                    case '"' -> builder.append('"');
                    case '\\' -> builder.append('\\');
                    case 'u' -> {
                        if (index + 4 < source.length()) {
                            String hex = source.substring(index + 1, index + 5);
                            try {
                                builder.append((char) Integer.parseInt(hex, 16));
                                index += 4;
                            } catch (NumberFormatException exception) {
                                builder.append('u');
                            }
                        } else {
                            builder.append('u');
                        }
                    }
                    default -> builder.append(current);
                }
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else if (current == '"') {
                return new JsonStringParseResult(builder.toString(), index + 1);
            } else {
                builder.append(current);
            }
            index++;
        }
        return new JsonStringParseResult(builder.toString(), source.length());
    }

    record JsonStringParseResult(String value, int nextIndex) {
    }
}
