package com.csc61204.ets.service;

import com.csc61204.ets.AppBranding;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.User;

import java.util.List;

/** Builds Gemini RAG prompts from alumni profile and enrollment history. */
final class GeminiPromptBuilder {

    private GeminiPromptBuilder() {
    }

    static String buildPrompt(User alumni, List<CourseEnrollment> enrollments) {
        StringBuilder context = new StringBuilder();
        context.append("You are a lifelong learning advisor for ").append(AppBranding.APP_NAME).append(".\n");
        context.append("Write ONLY the final alumni-facing advice. Do not show retrieval, matching, mapping, reasoning, or drafting notes.\n");
        context.append("Use English only. Do not use code blocks or tables.\n");
        context.append("Use exactly these section titles:\n");
        context.append("1) Learning Progress Overview\n");
        context.append("2) Skill Gaps to Address\n");
        context.append("3) Next Course Action Plan\n");
        context.append("Target length: 220-320 words. Complete all three sections.\n\n");
        context.append("Alumni:\n");
        context.append("- ID: ").append(alumni.getIdentifier()).append("\n");
        context.append("- Name: ").append(alumni.getFullName()).append("\n");
        context.append("- Email: ").append(alumni.getEmail()).append("\n\n");
        context.append("Retrieved enrollment summary from SQLite (skill focus, level, medals, domains):\n");
        context.append(LearningAdviceContextBuilder.buildProgressSummary(enrollments)).append("\n\n");
        context.append("Retrieved skill-gap summary from SQLite (domains, missing levels, next steps):\n");
        context.append(LearningAdviceContextBuilder.buildSkillGapSummary(enrollments)).append("\n\n");
        context.append("Important instruction: Base your advice on skill domains, skill focuses, and course levels ");
        context.append("(Beginner, Intermediate, Advanced). Recommend concrete next courses or domains. ");
        context.append("Do not mention the word 'retrieved' in the final answer.");
        return context.toString();
    }
}
