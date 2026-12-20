package com.alibaba.cloud.ai.dataagent.entity.evaluation;
import lombok.Data; import java.time.LocalDateTime;
@Data public class BirdCaseRun { private Long id; private Long runId; private Long caseId; private String status; private String predictedSql; private String errorType; private String errorMessage; private String traceSummary; private Boolean exactMatch; private Boolean executionCorrect; private Double score; private Long latencyMs; private LocalDateTime startedAt; private LocalDateTime finishedAt; }
