<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="召回数量" type="number" :min="1" :max="50" :model-value="config.topK ?? 5" @update:model-value="update('topK', $event)" />
	<NodeConfigField label="相似度阈值" type="number" :min="0" :max="1" :step="0.05" :model-value="config.similarityThreshold ?? 0.5" @update:model-value="update('similarityThreshold', $event)" />
</template>
