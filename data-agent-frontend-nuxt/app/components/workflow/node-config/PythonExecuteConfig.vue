<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="执行超时（秒）" type="number" :min="1" :max="600" :model-value="config.timeoutSeconds ?? 60" @update:model-value="update('timeoutSeconds', $event)" />
	<NodeConfigField label="允许网络访问" type="checkbox" :model-value="config.allowNetwork ?? false" @update:model-value="update('allowNetwork', $event)" />
</template>
