package com.alibaba.cloud.ai.dataagent.entity.evaluation;
import lombok.Data; import java.time.LocalDateTime;
@Data public class BirdEvaluationRun { private Long id; private Long jobId; private String status; private Integer totalCount; private Integer successCount; private Integer passedCount; private Integer failedCount; private LocalDateTime startedAt; private LocalDateTime finishedAt; }
