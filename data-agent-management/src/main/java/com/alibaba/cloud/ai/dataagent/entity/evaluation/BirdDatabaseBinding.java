package com.alibaba.cloud.ai.dataagent.entity.evaluation;

import lombok.Data;

@Data
public class BirdDatabaseBinding {
    private Long id;
    private Long datasetId;
    private String dbId;
    private Integer datasourceId;
    private String schemaSnapshot;
    private Boolean readOnly;
}
