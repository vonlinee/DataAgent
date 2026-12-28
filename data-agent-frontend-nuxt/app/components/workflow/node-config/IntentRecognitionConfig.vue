<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="意图类别" type="textarea" :model-value="config.intentOptions ?? '数据查询\n数据分析\n其他'" @update:model-value="update('intentOptions', $event)" />
	<NodeConfigField label="识别置信度阈值" type="number" :min="0" :max="1" :step="0.05" :model-value="config.confidenceThreshold ?? 0.7" @update:model-value="update('confidenceThreshold', $event)" />
</template>
