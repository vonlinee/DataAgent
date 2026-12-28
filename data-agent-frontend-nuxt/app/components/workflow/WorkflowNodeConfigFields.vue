<script setup lang="ts">
export interface WorkflowConfigField {
	key: string;
	label: string;
	type: 'text' | 'textarea' | 'number' | 'select' | 'checkbox';
	defaultValue?: unknown;
	min?: number;
	max?: number;
	step?: number;
	options?: Array<{ label: string; value: string }>;
}

const props = defineProps<{
	fields: WorkflowConfigField[];
	config: Record<string, unknown>;
}>();
const emit = defineEmits<{
	'update:config': [config: Record<string, unknown>];
}>();

function valueOf(field: WorkflowConfigField) {
	return props.config[field.key] ?? field.defaultValue ?? '';
}

function updateField(field: WorkflowConfigField, value: unknown) {
	emit('update:config', { ...props.config, [field.key]: value });
}
</script>

<template>
	<template v-if="fields.length">
		<div v-for="field in fields" :key="field.key" class="form-group">
			<label v-if="field.type !== 'checkbox'" :for="`node-config-${field.key}`">
				{{ field.label }}
			</label>
			<textarea
				v-if="field.type === 'textarea'"
				:id="`node-config-${field.key}`"
				:value="valueOf(field) as string"
				class="form-textarea"
				rows="4"
				@input="updateField(field, ($event.target as HTMLTextAreaElement).value)"
			/>
			<input
				v-else-if="field.type === 'number'"
				:id="`node-config-${field.key}`"
				:value="valueOf(field) as number"
				class="form-input"
				type="number"
				:min="field.min"
				:max="field.max"
				:step="field.step ?? 1"
				@input="updateField(field, Number(($event.target as HTMLInputElement).value))"
			/>
			<select
				v-else-if="field.type === 'select'"
				:id="`node-config-${field.key}`"
				:value="valueOf(field) as string"
				class="form-select"
				@change="updateField(field, ($event.target as HTMLSelectElement).value)"
			>
				<option v-for="option in field.options" :key="option.value" :value="option.value">
					{{ option.label }}
				</option>
			</select>
			<label v-else-if="field.type === 'checkbox'" class="checkbox-field">
				<input
					:id="`node-config-${field.key}`"
					:checked="Boolean(valueOf(field))"
					type="checkbox"
					@change="updateField(field, ($event.target as HTMLInputElement).checked)"
				/>
				{{ field.label }}
			</label>
			<input
				v-else
				:id="`node-config-${field.key}`"
				:value="valueOf(field) as string"
				class="form-input"
				type="text"
				@input="updateField(field, ($event.target as HTMLInputElement).value)"
			/>
		</div>
	</template>
	<p v-else class="empty-config">此节点类型暂无可编辑配置。</p>
</template>

<style scoped>
.form-group {
	margin-bottom: 14px;
}

.form-group > label {
	display: block;
	margin-bottom: 5px;
	font-size: 12px;
	color: #666;
}

.form-input,
.form-select {
	width: 100%;
	height: 34px;
	padding: 0 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	background: #fff;
	font: inherit;
	box-sizing: border-box;
}

.form-textarea {
	width: 100%;
	padding: 8px 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	font: inherit;
	box-sizing: border-box;
	resize: vertical;
}

.checkbox-field {
	display: flex !important;
	align-items: center;
	gap: 8px;
}

.empty-config {
	margin: 0;
	padding: 12px;
	border-radius: 6px;
	background: #fafafa;
	color: #888;
	font-size: 12px;
}
</style>
