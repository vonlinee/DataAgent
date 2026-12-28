/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.cloud.ai.dataagent.workflow;

import java.util.List;

import static com.alibaba.cloud.ai.dataagent.constant.Constant.EVIDENCE_RECALL_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.FEASIBILITY_ASSESSMENT_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.HUMAN_FEEDBACK_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.INTENT_RECOGNITION_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.PLAN_EXECUTOR_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.PLANNER_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.PYTHON_ANALYZE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.PYTHON_EXECUTE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.PYTHON_GENERATE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.QUERY_ENHANCE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.REPORT_GENERATOR_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.SCHEMA_RECALL_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.SEMANTIC_CONSISTENCY_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.SQL_EXECUTE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.SQL_GENERATE_NODE;
import static com.alibaba.cloud.ai.dataagent.constant.Constant.TABLE_RELATION_NODE;

/** Node metadata used by the workflow editor's node library. */
public final class WorkflowNodeCatalog {

	private static final List<WorkflowNode> NODES = List.of(
			new WorkflowNode(INTENT_RECOGNITION_NODE, "意图识别"),
			new WorkflowNode(EVIDENCE_RECALL_NODE, "证据召回"),
			new WorkflowNode(QUERY_ENHANCE_NODE, "问题增强"),
			new WorkflowNode(SCHEMA_RECALL_NODE, "Schema 召回"),
			new WorkflowNode(TABLE_RELATION_NODE, "表关系分析"),
			new WorkflowNode(FEASIBILITY_ASSESSMENT_NODE, "可行性评估"),
			new WorkflowNode(SQL_GENERATE_NODE, "SQL 生成"),
			new WorkflowNode(PLANNER_NODE, "计划生成"),
			new WorkflowNode(PLAN_EXECUTOR_NODE, "计划执行"),
			new WorkflowNode(PYTHON_GENERATE_NODE, "Python 生成"),
			new WorkflowNode(PYTHON_EXECUTE_NODE, "Python 执行"),
			new WorkflowNode(PYTHON_ANALYZE_NODE, "Python 分析"),
			new WorkflowNode(REPORT_GENERATOR_NODE, "报告生成"),
			new WorkflowNode(SEMANTIC_CONSISTENCY_NODE, "语义一致性校验"),
			new WorkflowNode(SQL_EXECUTE_NODE, "SQL 执行"),
			new WorkflowNode(HUMAN_FEEDBACK_NODE, "人工审核"));

	private WorkflowNodeCatalog() {
	}

	/** Returns the node metadata available to visual workflow editors. */
	public static List<WorkflowNode> nodes() {
		return NODES;
	}

	/** A workflow node's stable type identifier and display label. */
	public record WorkflowNode(String type, String label) {
	}

}
