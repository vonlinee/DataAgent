<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
</script>

<template>
	<NodeConfigField label="审核方式" type="select" :options="[{ label: '必须审核', value: 'required' }, { label: '可跳过', value: 'optional' }]" :model-value="config.reviewMode ?? 'required'" @update:model-value="emit('update:config', { ...props.config, reviewMode: $event })" />
</template>
