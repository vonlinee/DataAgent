package com.alibaba.cloud.ai.dataagent.evaluation.bird;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts a single read-only SQL statement from an agent answer. */
public final class BirdSqlPredictionExtractor {

    private static final Pattern FENCED = Pattern.compile("```(?:sql)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);
    private static final Pattern STATEMENT = Pattern.compile("(?is)\\b(select|with)\\b[\\s\\S]*");

    public ExtractionResult extract(String answer) {
        if (answer == null || answer.isBlank()) {
            return new ExtractionResult(null, Source.NOT_FOUND, "empty answer");
        }
        String candidate = answer.trim();
        Matcher fenced = FENCED.matcher(candidate);
        if (fenced.find()) {
            candidate = fenced.group(1).trim();
        }
        Matcher statement = STATEMENT.matcher(candidate);
        if (statement.find()) {
            candidate = statement.group().trim();
        }
        candidate = candidate.replaceAll(";+$", "").trim();
        String lower = candidate.toLowerCase(Locale.ROOT);
        if (candidate.isBlank()) {
            return new ExtractionResult(null, Source.NOT_FOUND, "no SQL statement");
        }
        if (!(lower.startsWith("select") || lower.startsWith("with"))) {
            return new ExtractionResult(null, Source.INVALID, "only SELECT/WITH statements are allowed");
        }
        if (candidate.contains(";")) {
            return new ExtractionResult(null, Source.INVALID, "multiple SQL statements are not allowed");
        }
        return new ExtractionResult(candidate, fenced.find(0) ? Source.FENCED_ANSWER : Source.FINAL_ANSWER, null);
    }

    public enum Source { TOOL_EXECUTION, FENCED_ANSWER, FINAL_ANSWER, NOT_FOUND, INVALID }

    public record ExtractionResult(String sql, Source source, String error) { }
}
