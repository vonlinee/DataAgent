<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="最大返回行数" type="number" :min="1" :max="100000" :model-value="config.maxRows ?? 1000" @update:model-value="update('maxRows', $event)" />
	<NodeConfigField label="执行超时（秒）" type="number" :min="1" :max="600" :model-value="config.timeoutSeconds ?? 30" @update:model-value="update('timeoutSeconds', $event)" />
</template>
