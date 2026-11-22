<template>
	<div class="sql-fragment-preview"><code v-html="highlightedSql" /></div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { hljs } from '~/utils/markdown/markdown-plugin-highlight';

const props = defineProps<{
	sql: string;
}>();

const highlightedSql = computed(
	() => hljs.highlight(props.sql || '', { language: 'sql' }).value,
);
</script>

<style scoped>
.sql-fragment-preview {
	margin: 0;
	padding: 10px 12px;
	max-width: 620px;
	max-height: 320px;
	overflow: auto;
	border-radius: 4px;
	background: #f8fafc;
	color: #1e293b;
	font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
	font-size: 12px;
	line-height: 1.55;
	white-space: pre-wrap;
}
</style>
