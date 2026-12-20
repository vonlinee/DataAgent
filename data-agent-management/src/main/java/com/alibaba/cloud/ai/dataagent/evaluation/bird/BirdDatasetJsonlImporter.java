package com.alibaba.cloud.ai.dataagent.evaluation.bird;

import com.alibaba.cloud.ai.dataagent.entity.evaluation.BirdCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Imports BIRD records from the JSONL interchange format. */
public final class BirdDatasetJsonlImporter {

    private final ObjectMapper objectMapper;

    public BirdDatasetJsonlImporter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<BirdCase> read(InputStream input, Long datasetId) throws IOException {
        List<BirdCase> cases = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            int index = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                JsonNode row = objectMapper.readTree(line);
                BirdCase item = new BirdCase();
                item.setDatasetId(datasetId);
                item.setCaseIndex(index++);
                item.setDbId(text(row, "db_id", "dbId"));
                item.setQuestion(text(row, "question"));
                item.setEvidence(text(row, "evidence"));
                item.setGoldSql(text(row, "SQL", "sql", "gold_sql"));
                item.setDifficulty(text(row, "difficulty"));
                item.setMetadataJson(row.toString());
                item.setEnabled(true);
                if (item.getDbId() == null || item.getQuestion() == null || item.getGoldSql() == null) {
                    throw new IOException("BIRD JSONL row " + index + " must include db_id, question and SQL");
                }
                cases.add(item);
            }
        }
        if (cases.isEmpty()) throw new IOException("BIRD JSONL file contains no cases");
        return cases;
    }

    private static String text(JsonNode row, String... names) {
        for (String name : names) {
            JsonNode value = row.get(name);
            if (value != null && !value.isNull() && !value.asText().isBlank()) return value.asText();
        }
        return null;
    }
}
