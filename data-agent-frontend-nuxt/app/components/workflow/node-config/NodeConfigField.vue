<script setup lang="ts">
const props = defineProps<{
	modelValue: unknown;
	label: string;
	type?: 'text' | 'textarea' | 'number' | 'select' | 'checkbox';
	options?: Array<{ label: string; value: string }>;
	min?: number;
	max?: number;
	step?: number;
	rows?: number;
}>();
const emit = defineEmits<{ 'update:modelValue': [value: unknown] }>();
</script>

<template>
	<label v-if="props.type === 'checkbox'" class="checkbox-field">
		<input
			:checked="Boolean(props.modelValue)"
			type="checkbox"
			@change="emit('update:modelValue', ($event.target as HTMLInputElement).checked)"
		/>
		{{ props.label }}
	</label>
	<div v-else class="field">
		<label>{{ props.label }}</label>
		<textarea
			v-if="props.type === 'textarea'"
			:value="String(props.modelValue ?? '')"
			:rows="props.rows ?? 4"
			@input="emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
		/>
		<select
			v-else-if="props.type === 'select'"
			:value="String(props.modelValue ?? '')"
			@change="emit('update:modelValue', ($event.target as HTMLSelectElement).value)"
		>
			<option v-for="option in props.options" :key="option.value" :value="option.value">
				{{ option.label }}
			</option>
		</select>
		<input
			v-else
			:value="String(props.modelValue ?? '')"
			:type="props.type ?? 'text'"
			:min="props.min"
			:max="props.max"
			:step="props.step ?? 1"
			@input="
				emit(
					'update:modelValue',
					props.type === 'number'
						? Number(($event.target as HTMLInputElement).value)
						: ($event.target as HTMLInputElement).value,
				)
			"
		/>
	</div>
</template>

<style scoped>
.field {
	display: grid;
	gap: 5px;
	margin-bottom: 14px;
}

.field > label {
	font-size: 12px;
	color: #666;
}

input:not([type='checkbox']),
textarea,
select {
	width: 100%;
	min-height: 34px;
	padding: 7px 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	background: #fff;
	font: inherit;
	box-sizing: border-box;
}

textarea {
	resize: vertical;
}

.checkbox-field {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 14px;
	font-size: 12px;
	color: #666;
}
</style>
