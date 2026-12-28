<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="SQL 生成提示词" type="textarea" :model-value="config.prompt ?? ''" @update:model-value="update('prompt', $event)" />
	<NodeConfigField label="最大重试次数" type="number" :min="0" :max="10" :model-value="config.maxRetries ?? 2" @update:model-value="update('maxRetries', $event)" />
</template>
