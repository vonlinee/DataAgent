package com.alibaba.cloud.ai.dataagent.workflow.model;

import lombok.Data;

@Data
public class WorkflowNodeInsert {

	private Long agentId;

	private String nodeId;

	private String nodeType;

	private String nodeName;

	private Double x;

	private Double y;

	private String config;

	private int sortOrder;

}
