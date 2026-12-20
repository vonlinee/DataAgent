package com.alibaba.cloud.ai.dataagent.entity.evaluation;
import lombok.Data; import java.time.LocalDateTime;
@Data public class BirdCase { private Long id; private Long datasetId; private Integer caseIndex; private String dbId; private String question; private String evidence; private String goldSql; private String difficulty; private String metadataJson; private Boolean enabled; private LocalDateTime createTime; }
