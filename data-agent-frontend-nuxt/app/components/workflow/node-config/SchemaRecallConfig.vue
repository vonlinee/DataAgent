<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
function update(key: string, value: unknown) {
	emit('update:config', { ...props.config, [key]: value });
}
</script>

<template>
	<NodeConfigField label="召回表数量" type="number" :min="1" :max="100" :model-value="config.topK ?? 10" @update:model-value="update('topK', $event)" />
	<NodeConfigField label="包含视图" type="checkbox" :model-value="config.includeViews ?? true" @update:model-value="update('includeViews', $event)" />
</template>
