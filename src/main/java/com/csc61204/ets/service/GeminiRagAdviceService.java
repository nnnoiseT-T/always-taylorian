package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.User;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/** Gemini API client with graceful offline fallback. */
public class GeminiRagAdviceService {

    private static final String API_KEY_ENV = "GEMINI_API_KEY";
    private static final String MODEL = "gemini-flash-latest";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    /** Calls Gemini with retrieved enrollment context, or returns fallback text. */
    public String generateAdvice(User alumni, List<CourseEnrollment> enrollments, String fallbackAdvice) {
        String apiKey = System.getenv(API_KEY_ENV);
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackAdvice + "\n\n[Gemini not called: GEMINI_API_KEY environment variable is not set.]";
        }
        if (enrollments == null || enrollments.isEmpty()) {
            return "No course enrollments found yet. Complete at least one course before generating Gemini RAG advice.";
        }

        String prompt = GeminiPromptBuilder.buildPrompt(alumni, enrollments);
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + MODEL
                + ":generateContent";

        String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "%s"
                        }
                      ]
                    }
                  ],
                  "generationConfig": {
                    "temperature": 0.35,
                    "maxOutputTokens": 2048
                  }
                }
                """.formatted(GeminiResponseParser.escapeJson(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .header("X-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return fallbackAdvice + "\n\n[Gemini call failed with HTTP " + response.statusCode() + ".]";
            }
            String generatedText = GeminiResponseParser.extractText(response.body());
            String finishReason = GeminiResponseParser.extractFinishReason(response.body());
            if (finishReason != null && !"STOP".equalsIgnoreCase(finishReason)) {
                return generatedText + "\n\n[Gemini finish reason: " + finishReason + "]";
            }
            return generatedText;
        } catch (IOException exception) {
            return fallbackAdvice + "\n\n[Gemini call failed: " + exception.getMessage() + "]";
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return fallbackAdvice + "\n\n[Gemini call interrupted.]";
        }
    }
}
