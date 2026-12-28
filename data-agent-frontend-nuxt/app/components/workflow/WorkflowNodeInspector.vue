<script setup lang="ts">
/* eslint-disable @typescript-eslint/no-explicit-any */
import { workflowNodeConfigComponent } from './node-config';

const props = defineProps<{ node: Record<string, any> | null }>();
const emit = defineEmits<{
	update: [config: Record<string, any>];
	close: [];
	delete: [];
}>();
</script>

<template>
	<div class="inspector">
		<header class="inspector-header">
			<h3>节点配置</h3>
			<v-btn
				icon="mdi-close"
				variant="text"
				aria-label="关闭节点配置"
				@click="emit('close')"
			/>
			<v-btn color="error" variant="tonal" prepend-icon="mdi-delete-outline" @click="emit('delete')">
				删除节点
			</v-btn>
		</header>
		<div v-if="props.node" class="inspector-content">
			<v-text-field
				:model-value="props.node.label"
				label="节点名称"
				variant="outlined"
				density="compact"
				@update:model-value="emit('update', { label: $event })"
			/>
			<component
				:is="workflowNodeConfigComponent(props.node.kind || props.node.type || '')"
				:config="props.node.config || {}"
				@update:config="emit('update', { config: $event })"
			/>
		</div>
		<p v-else>点击画布节点查看详情和配置</p>
	</div>
</template>

<style scoped>
.inspector {
	min-height: 100%;
	padding: 20px;
	background: #fff;
}
.inspector-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 18px;
}
.inspector-header h3 {
	margin: 0;
}
.inspector-content {
	padding-top: 8px;
}
.inspector p {
	color: #64748b;
}
</style>
