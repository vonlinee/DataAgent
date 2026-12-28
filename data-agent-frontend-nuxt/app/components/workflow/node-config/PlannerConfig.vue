<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="最大计划步骤" type="number" :min="1" :max="30" :model-value="config.maxSteps ?? 8" @update:model-value="update('maxSteps', $event)" />
	<NodeConfigField label="规划提示词" type="textarea" :model-value="config.prompt ?? ''" @update:model-value="update('prompt', $event)" />
</template>
