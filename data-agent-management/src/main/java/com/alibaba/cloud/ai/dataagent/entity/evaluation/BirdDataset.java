package com.alibaba.cloud.ai.dataagent.entity.evaluation;
import lombok.Data; import java.time.LocalDateTime;
@Data public class BirdDataset { private Long id; private String name; private String description; private String version; private String split; private Integer caseCount; private String status; private LocalDateTime createTime; private LocalDateTime updateTime; }
