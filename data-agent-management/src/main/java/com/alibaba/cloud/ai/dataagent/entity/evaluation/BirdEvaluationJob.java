package com.alibaba.cloud.ai.dataagent.entity.evaluation;
import lombok.Data; import java.time.LocalDateTime;
@Data public class BirdEvaluationJob { private Long id; private String name; private Long datasetId; private Long agentId; private Integer concurrency; private Integer timeoutSeconds; private String status; private LocalDateTime createTime; private LocalDateTime updateTime; }
