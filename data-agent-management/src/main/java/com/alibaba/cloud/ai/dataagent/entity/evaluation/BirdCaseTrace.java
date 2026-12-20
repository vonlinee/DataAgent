package com.alibaba.cloud.ai.dataagent.entity.evaluation;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BirdCaseTrace {
    private Long id;
    private Long caseRunId;
    private Integer sequence;
    private String eventType;
    private String text;
    private LocalDateTime createTime;
}
