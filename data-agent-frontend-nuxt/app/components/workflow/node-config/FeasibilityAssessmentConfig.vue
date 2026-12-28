<script setup lang="ts">
import NodeConfigField from './NodeConfigField.vue';

const props = defineProps<{ config: Record<string, unknown> }>();
const emit = defineEmits<{ 'update:config': [config: Record<string, unknown>] }>();
</script>

<template>
	<NodeConfigField label="评估严格度" type="select" :options="[{ label: '宽松', value: 'relaxed' }, { label: '平衡', value: 'balanced' }, { label: '严格', value: 'strict' }]" :model-value="config.strictness ?? 'balanced'" @update:model-value="emit('update:config', { ...props.config, strictness: $event })" />
</template>
