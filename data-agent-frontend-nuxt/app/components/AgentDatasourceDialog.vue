<template>
	<v-dialog v-model="dialog" max-width="760" scrollable>
		<v-card rounded="lg">
			<v-card-title class="d-flex align-center justify-space-between px-6 py-4">
				<div>
					<div class="text-h6 font-weight-bold">关联数据源</div>
					<div class="text-body-2 text-medium-emphasis mt-1">
						{{ agentName }}
					</div>
				</div>
				<v-btn
					icon="mdi-close"
					variant="text"
					aria-label="关闭"
					@click="dialog = false"
				/>
			</v-card-title>
			<v-divider />
			<v-card-text class="pa-6">
				<div class="d-flex align-end ga-3 mb-6">
					<v-select
						v-model="selectedDatasourceId"
						:items="availableDatasources"
						:item-title="datasourceTitle"
						item-value="id"
						label="选择数据源"
						placeholder="选择要关联的数据源"
						no-data-text="没有可关联的数据源"
						variant="outlined"
						density="comfortable"
						hide-details
						:loading="loading"
						class="flex-grow-1 datasource-picker"
					/>
					<v-btn
						color="primary"
						prepend-icon="mdi-link-variant-plus"
						height="56"
						:disabled="selectedDatasourceId == null"
						:loading="saving"
						class="text-none datasource-add-button"
						@click="addDatasource"
					>
						添加关联
					</v-btn>
				</div>

				<div class="d-flex align-center justify-space-between mb-3">
					<h2 class="text-subtitle-1 font-weight-bold">已关联的数据源</h2>
					<span class="text-body-2 text-medium-emphasis"
						>{{ associations.length }} 个</span
					>
				</div>
				<v-list
					v-if="associations.length"
					class="pa-0 association-list"
					lines="two"
				>
					<v-list-item
						v-for="association in associations"
						:key="association.datasourceId"
						class="px-3"
					>
						<template #prepend>
							<v-avatar color="blue-lighten-5" rounded="lg" class="mr-3">
								<v-icon color="primary">mdi-database-outline</v-icon>
							</v-avatar>
						</template>
						<v-list-item-title class="font-weight-medium">
							{{
								association.datasource?.name ||
								`数据源 ${association.datasourceId}`
							}}
							<v-chip
								v-if="association.isActive === 1"
								size="x-small"
								color="success"
								variant="tonal"
								class="ml-2"
							>
								当前使用
							</v-chip>
						</v-list-item-title>
						<v-list-item-subtitle>
							{{ association.datasource?.type || '未知类型' }}
							<span class="mx-1">·</span>
							{{ association.selectTables?.length || 0 }} 张已选数据表
						</v-list-item-subtitle>
						<template #append>
							<div class="d-flex align-center ga-1">
								<v-tooltip
									:text="
										association.isActive === 1
											? '当前运行数据源'
											: '设为运行数据源'
									"
									location="top"
								>
									<template #activator="{ props: tooltipProps }">
										<v-btn
											v-bind="tooltipProps"
											icon="mdi-check-circle-outline"
											variant="text"
											:color="association.isActive === 1 ? 'success' : 'grey'"
											:disabled="association.isActive === 1 || saving"
											aria-label="设为当前运行数据源"
											@click="setActive(association)"
										/>
									</template>
								</v-tooltip>
								<v-tooltip text="移除关联" location="top">
									<template #activator="{ props: tooltipProps }">
										<v-btn
											v-bind="tooltipProps"
											icon="mdi-link-variant-off"
											variant="text"
											color="error"
											:disabled="saving"
											aria-label="移除数据源关联"
											@click="removeDatasource(association)"
										/>
									</template>
								</v-tooltip>
							</div>
						</template>
					</v-list-item>
				</v-list>
				<div v-else class="text-center py-10 text-medium-emphasis">
					<v-icon icon="mdi-database-off-outline" size="36" class="mb-2" />
					<div>该智能体还没有关联数据源</div>
				</div>
			</v-card-text>
			<v-divider />
			<v-card-actions class="px-6 py-4 justify-end">
				<v-btn variant="text" @click="dialog = false">关闭</v-btn>
			</v-card-actions>
		</v-card>
	</v-dialog>
</template>

<script setup lang="ts">
import agentDatasourceService, {
	type AgentDatasource,
} from '~/services/agentDatasource';
import datasourceService, { type Datasource } from '~/services/datasource';

const props = defineProps<{
	modelValue: boolean;
	agentId: number;
	agentName: string;
}>();
const emit = defineEmits<{ 'update:modelValue': [value: boolean] }>();
const { $tip } = useNuxtApp();
const { showConfirm } = useConfirm();

const dialog = computed({
	get: () => props.modelValue,
	set: (value: boolean) => emit('update:modelValue', value),
});
const loading = ref(false);
const saving = ref(false);
const associations = ref<AgentDatasource[]>([]);
const datasources = ref<Datasource[]>([]);
const selectedDatasourceId = ref<number | null>(null);
const linkedIds = computed(
	() => new Set(associations.value.map((item) => item.datasourceId)),
);
const availableDatasources = computed(() =>
	datasources.value.filter(
		(item) => item.id != null && !linkedIds.value.has(item.id),
	),
);

function datasourceTitle(item: Datasource) {
	return `${item.name}（${item.type || '未知类型'}）`;
}

watch(
	() => [props.modelValue, props.agentId] as const,
	async ([opened]) => {
		if (opened) await loadData();
	},
	{ immediate: true },
);

async function loadData() {
	loading.value = true;
	try {
		const [linked, all] = await Promise.all([
			agentDatasourceService.getAgentDatasources(String(props.agentId)),
			datasourceService.getAllDatasource(),
		]);
		associations.value = linked.data || [];
		datasources.value = all.filter((item) => item.status === 'active');
	} catch {
		$tip('加载数据源关联失败', { icon: 'mdi-alert-circle', color: 'error' });
	} finally {
		loading.value = false;
	}
}

async function addDatasource() {
	if (selectedDatasourceId.value == null) return;
	saving.value = true;
	try {
		await agentDatasourceService.addDatasourceToAgent(
			String(props.agentId),
			selectedDatasourceId.value,
		);
		selectedDatasourceId.value = null;
		await loadData();
		$tip('数据源关联已添加');
	} catch {
		$tip('添加数据源关联失败', { icon: 'mdi-alert-circle', color: 'error' });
	} finally {
		saving.value = false;
	}
}

async function setActive(association: AgentDatasource) {
	if (association.datasourceId == null) return;
	saving.value = true;
	try {
		await agentDatasourceService.toggleDatasourceForAgent(
			String(props.agentId),
			{
				datasourceId: association.datasourceId,
				isActive: true,
			},
		);
		await loadData();
		$tip('运行数据源已切换');
	} catch {
		$tip('切换运行数据源失败', { icon: 'mdi-alert-circle', color: 'error' });
	} finally {
		saving.value = false;
	}
}

async function removeDatasource(association: AgentDatasource) {
	if (association.datasourceId == null) return;
	showConfirm({
		title: '移除数据源关联',
		message: `确定将“${association.datasource?.name || `数据源 ${association.datasourceId}`}”从该智能体移除吗？`,
		icon: 'mdi-link-variant-off',
		confirmText: '确认移除',
		onConfirm: async () => {
			saving.value = true;
			try {
				await agentDatasourceService.removeDatasourceFromAgent(
					String(props.agentId),
					association.datasourceId!,
				);
				await loadData();
				$tip('数据源关联已移除');
			} catch {
				$tip('移除数据源关联失败', {
					icon: 'mdi-alert-circle',
					color: 'error',
				});
			} finally {
				saving.value = false;
			}
		},
	});
}
</script>

<style scoped>
.datasource-picker :deep(.v-field) {
	height: 56px;
}

.datasource-picker :deep(.v-field__input) {
	min-height: 56px;
}

.datasource-add-button {
	min-width: 0;
}

.association-list {
	border: 1px solid rgba(var(--v-border-color), var(--v-border-opacity));
	border-radius: 8px;
}
</style>
