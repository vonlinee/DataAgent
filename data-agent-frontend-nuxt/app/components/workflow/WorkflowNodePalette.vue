<!--
	Workflow Node Palette
-->
<script setup lang="ts">
const emit = defineEmits<{ add: [type: string, label: string] }>();
const nodes = [
	'intent_recognition',
	'evidence_recall',
	'query_enhance',
	'schema_recall',
	'table_relation',
	'feasibility_assessment',
	'planner',
	'plan_executor',
	'sql_generate',
	'semantic_consistency',
	'sql_execute',
	'python_generate',
	'python_execute',
	'python_analyze',
	'report_generator',
	'human_feedback',
].map((type) => ({ type, label: type.replaceAll('_', ' '), description: '' }));
</script>
<template>
	<aside class="palette">
		<button
			v-for="node in nodes"
			:key="node.type"
			class="palette-item"
			draggable="true"
			@dragstart="
				(event) => {
					if (event.dataTransfer) {
						event.dataTransfer.setData('text/plain', JSON.stringify(node));
						event.dataTransfer.effectAllowed = 'copy';
					}
				}
			"
			@click="emit('add', node.type, node.label)"
		>
			<strong>{{ node.label }}</strong
			><span>{{ node.description }}</span>
		</button>
	</aside>
</template>
<style scoped>
.palette {
	width: 280px;
	padding: 20px;
	overflow: auto;
	background: #fff;
	border-right: 1px solid #e2e8f0;
}
.palette h3 {
	margin: 0 0 4px;
}
.palette p {
	color: #64748b;
	margin: 0 0 16px;
}
.palette-item {
	display: flex;
	flex-direction: column;
	gap: 6px;
	width: 100%;
	padding: 16px;
	margin: 12px 0;
	text-align: left;
	background: #fff;
	border: 1px solid #3b82f6;
	border-radius: 12px;
	cursor: pointer;
}
.palette-item strong {
	font-size: 17px;
}
.palette-item span {
	color: #64748b;
	font-size: 13px;
}
</style>
