<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
</script>

<template>
	<NodeConfigField label="步骤失败时停止" type="checkbox" :model-value="config.stopOnError ?? true" @update:model-value="emit('update:config', { ...props.config, stopOnError: $event })" />
</template>
