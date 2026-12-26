package com.alibaba.cloud.ai.dataagent.workflow.model;

import lombok.Data;

@Data
public class WorkflowEdgeInsert {

	private Long agentId;

	private String edgeId;

	private String source;

	private String target;

	private String edgeType;

	private String condition;

}
