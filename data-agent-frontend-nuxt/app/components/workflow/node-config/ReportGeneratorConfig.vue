<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="报告生成提示词" type="textarea" :model-value="config.prompt ?? ''" @update:model-value="update('prompt', $event)" />
	<NodeConfigField label="生成图表建议" type="checkbox" :model-value="config.includeChart ?? true" @update:model-value="update('includeChart', $event)" />
</template>
