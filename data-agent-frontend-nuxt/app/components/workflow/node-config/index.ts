import type { Component } from 'vue';
import EvidenceRecallConfig from './EvidenceRecallConfig.vue';
import FeasibilityAssessmentConfig from './FeasibilityAssessmentConfig.vue';
import HumanFeedbackConfig from './HumanFeedbackConfig.vue';
import IntentRecognitionConfig from './IntentRecognitionConfig.vue';
import PlanExecutorConfig from './PlanExecutorConfig.vue';
import PlannerConfig from './PlannerConfig.vue';
import PythonAnalyzeConfig from './PythonAnalyzeConfig.vue';
import PythonExecuteConfig from './PythonExecuteConfig.vue';
import PythonGenerateConfig from './PythonGenerateConfig.vue';
import QueryEnhanceConfig from './QueryEnhanceConfig.vue';
import ReportGeneratorConfig from './ReportGeneratorConfig.vue';
import SchemaRecallConfig from './SchemaRecallConfig.vue';
import SemanticConsistencyConfig from './SemanticConsistencyConfig.vue';
import SqlExecuteConfig from './SqlExecuteConfig.vue';
import SqlGenerateConfig from './SqlGenerateConfig.vue';
import TableRelationConfig from './TableRelationConfig.vue';
import EmptyNodeConfig from './EmptyNodeConfig.vue';

export const workflowNodeConfigComponents: Record<string, Component> = {
	intent_recognition: IntentRecognitionConfig,
	evidence_recall: EvidenceRecallConfig,
	query_enhance: QueryEnhanceConfig,
	schema_recall: SchemaRecallConfig,
	table_relation: TableRelationConfig,
	feasibility_assessment: FeasibilityAssessmentConfig,
	planner: PlannerConfig,
	plan_executor: PlanExecutorConfig,
	python_generate: PythonGenerateConfig,
	python_execute: PythonExecuteConfig,
	python_analyze: PythonAnalyzeConfig,
	report_generator: ReportGeneratorConfig,
	semantic_consistency: SemanticConsistencyConfig,
	sql_generate: SqlGenerateConfig,
	sql_execute: SqlExecuteConfig,
	human_feedback: HumanFeedbackConfig,
	start: EmptyNodeConfig,
	end: EmptyNodeConfig,
};

export function workflowNodeConfigComponent(type: string): Component {
	return workflowNodeConfigComponents[type] || EmptyNodeConfig;
}
