<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="最大关联表数量" type="number" :min="1" :max="50" :model-value="config.maxTables ?? 8" @update:model-value="update('maxTables', $event)" />
	<NodeConfigField label="关系分析深度" type="number" :min="1" :max="10" :model-value="config.maxDepth ?? 2" @update:model-value="update('maxDepth', $event)" />
</template>
