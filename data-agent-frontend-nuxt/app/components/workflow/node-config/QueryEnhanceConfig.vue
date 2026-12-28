<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
</script>

<template>
	<NodeConfigField label="问题增强提示词" type="textarea" :model-value="config.prompt ?? ''" @update:model-value="emit('update:config', { ...props.config, prompt: $event })" />
</template>
