/*
 * Copyright 2026-2026 the original author or authors.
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
package com.alibaba.cloud.ai.dataagent.constant

object Constant {
    const val PROJECT_PROPERTIES_PREFIX: String = "spring.ai.alibaba.data-agent"

    const val INPUT_KEY: String = "input"

    const val AGENT_ID: String = "agentId"

    const val SESSION_ID: String = "sessionId"

    const val USER_ID: String = "userId"

    const val DATASOURCE_ID: String = "datasourceId"

    const val MULTI_TURN_CONTEXT: String = "MULTI_TURN_CONTEXT"

    const val RESULT: String = "result"

    const val FINAL_ANSWER: String = "final_answer"

    const val NL2SQL_GRAPH_NAME: String = "nl2sqlGraph"

    const val INTENT_RECOGNITION_NODE_OUTPUT: String = "INTENT_RECOGNITION_NODE_OUTPUT"

    const val QUERY_ENHANCE_NODE_OUTPUT: String = "QUERY_ENHANCE_NODE_OUTPUT"

    const val FEASIBILITY_ASSESSMENT_NODE_OUTPUT: String = "FEASIBILITY_ASSESSMENT_NODE_OUTPUT"

    const val EVIDENCE: String = "EVIDENCE"

    const val TABLE_DOCUMENTS_FOR_SCHEMA_OUTPUT: String = "TABLE_DOCUMENTS_FOR_SCHEMA"

    const val SCHEMA_RECALL_NODE_OUTPUT: String = "SCHEMA_RECALL_NODE_OUTPUT"

    const val COLUMN_DOCUMENTS__FOR_SCHEMA_OUTPUT: String = "COLUMN_DOCUMENTS__FOR_SCHEMA_OUTPUT"

    const val TABLE_RELATION_OUTPUT: String = "TABLE_RELATION_OUTPUT"

    const val TABLE_RELATION_EXCEPTION_OUTPUT: String = "TABLE_RELATION_EXCEPTION_OUTPUT"

    const val TABLE_RELATION_RETRY_COUNT: String = "TABLE_RELATION_RETRY_COUNT"

    const val GENEGRATED_SEMANTIC_MODEL_PROMPT: String = "GENEGRATED_SEMANTIC_MODEL_PROMPT"

    const val SQL_GENERATE_OUTPUT: String = "SQL_GENERATE_OUTPUT"

    const val SQL_GENERATE_SCHEMA_MISSING_ADVICE: String = "SQL_GENERATE_SCHEMA_MISSING_ADVICE"

    const val SQL_GENERATE_COUNT: String = "SQL_GENERATE_COUNT"

    // 重新生成SQL的原因
    const val SQL_REGENERATE_REASON: String = "SQL_REGENERATE_REASON"

    const val SEMANTIC_CONSISTENCY_NODE_OUTPUT: String = "SEMANTIC_CONSISTENCY_NODE_OUTPUT"

    const val PLANNER_NODE_OUTPUT: String = "PLANNER_NODE_OUTPUT"

    const val SQL_EXECUTE_NODE_OUTPUT: String = "SQL_EXECUTE_NODE_OUTPUT"

    // dialect
    const val DB_DIALECT_TYPE: String = "DB_DIALECT_TYPE"

    // Plan当前需要执行的步骤编号
    const val PLAN_CURRENT_STEP: String = "PLAN_CURRENT_STEP"

    // Plan下一个需要进入的节点
    const val PLAN_NEXT_NODE: String = "PLAN_NEXT_NODE"

    // Plan validation
    const val PLAN_VALIDATION_STATUS: String = "PLAN_VALIDATION_STATUS"

    const val PLAN_VALIDATION_ERROR: String = "PLAN_VALIDATION_ERROR"

    const val PLAN_REPAIR_COUNT: String = "PLAN_REPAIR_COUNT"

    // Node KEY
    const val PLANNER_NODE: String = "PLANNER_NODE"

    const val PLAN_EXECUTOR_NODE: String = "PLAN_EXECUTOR_NODE"

    const val INTENT_RECOGNITION_NODE: String = "INTENT_RECOGNITION_NODE"

    const val EVIDENCE_RECALL_NODE: String = "EVIDENCE_RECALL_NODE"

    const val QUERY_ENHANCE_NODE: String = "QUERY_ENHANCE_NODE"

    const val FEASIBILITY_ASSESSMENT_NODE: String = "FEASIBILITY_ASSESSMENT_NODE"

    const val REPORT_GENERATOR_NODE: String = "REPORT_GENERATOR_NODE"

    const val SCHEMA_RECALL_NODE: String = "SCHEMA_RECALL_NODE"

    const val TABLE_RELATION_NODE: String = "TABLE_RELATION_NODE"

    const val SQL_GENERATE_NODE: String = "SQL_GENERATE_NODE"

    const val SQL_EXECUTE_NODE: String = "SQL_EXECUTE_NODE"

    const val SEMANTIC_CONSISTENCY_NODE: String = "SEMANTIC_CONSISTENCY_NODE"

    const val HUMAN_FEEDBACK_NODE: String = "HUMAN_FEEDBACK_NODE"

    // Keys related to Python code execution
    const val PYTHON_GENERATE_NODE: String = "PYTHON_GENERATE_NODE"

    const val PYTHON_EXECUTE_NODE: String = "PYTHON_EXECUTE_NODE"

    const val PYTHON_ANALYZE_NODE: String = "PYTHON_ANALYZE_NODE"

    const val SQL_RESULT_LIST_MEMORY: String = "SQL_RESULT_LIST_MEMORY"

    const val PYTHON_IS_SUCCESS: String = "PYTHON_IS_SUCCESS"

    const val PYTHON_TRIES_COUNT: String = "PYTHON_TRIES_COUNT"

    // 标记是否进入Python执行失败的降级模式（超过最大重试次数后触发）
    const val PYTHON_FALLBACK_MODE: String = "PYTHON_FALLBACK_MODE"

    // If code execution succeeds, output code running result; if fails, output error
    // information
    const val PYTHON_EXECUTE_NODE_OUTPUT: String = "PYTHON_EXECUTE_NODE_OUTPUT"

    const val PYTHON_GENERATE_NODE_OUTPUT: String = "PYTHON_GENERATE_NODE_OUTPUT"

    const val PYTHON_ANALYSIS_NODE_OUTPUT: String = "PYTHON_ANALYSIS_NODE_OUTPUT"

    // nl2sql接口预留相关
    const val IS_ONLY_NL2SQL: String = "IS_ONLY_NL2SQL"

    // 人类复核相关
    const val HUMAN_REVIEW_ENABLED: String = "HUMAN_REVIEW_ENABLED"

    // Human feedback data payload
    const val HUMAN_FEEDBACK_DATA: String = "HUMAN_FEEDBACK_DATA"

    // StreamEvent 常量
    const val STREAM_EVENT_COMPLETE: String = "complete"

    const val STREAM_EVENT_ERROR: String = "error"

    // Langfuse 追踪：threadId 透传到 graph state，用于 token 累计
    const val TRACE_THREAD_ID: String = "TRACE_THREAD_ID"
}


// Document中metadata中存储的key
object DocumentMetadataConstant {
    // column
    const val COLUMN: String = "column"

    // table
    const val TABLE: String = "table"

    // name
    const val NAME: String = "name"

    // tableName
    const val TABLE_NAME: String = "tableName"

    // vectorType
    const val VECTOR_TYPE: String = "vectorType"

    // knowledgeId
    const val DB_AGENT_KNOWLEDGE_ID: String = "agentKnowledgeId"

    // FAQ/DOCUMENT/QA
    const val CONCRETE_AGENT_KNOWLEDGE_TYPE: String = "concreteAgentKnowledgeType"

    // 智能体的知识
    const val AGENT_KNOWLEDGE: String = "agentKnowledge"

    // businessTerm
    const val BUSINESS_TERM: String = "businessTerm"

    // businessTermId
    const val DB_BUSINESS_TERM_ID: String = "businessTermId"
}
