<template>
	<v-dialog v-model="dialog" max-width="900" scrollable>
		<v-card rounded="lg">
			<v-card-title class="d-flex align-center justify-space-between px-6 py-4">
				<div>
					<div class="text-h6 font-weight-bold">预设问题管理</div>
					<div class="text-body-2 text-medium-emphasis mt-1">
						{{ agentName }}
					</div>
				</div>
				<v-btn
					icon="mdi-close"
					variant="text"
					aria-label="关闭"
					@click="closeDialog"
				/>
			</v-card-title>
			<v-divider />

			<template v-if="editingQuestion !== undefined">
				<v-card-text class="pa-6">
					<v-form ref="formRef" @submit.prevent="saveQuestion">
						<v-textarea
							v-model="form.question"
							label="问题内容"
							placeholder="输入用户可以直接提出的问题"
							:rules="questionRules"
							rows="3"
							variant="outlined"
						/>
						<v-switch
							v-model="form.isActive"
							label="在智能体欢迎页展示"
							color="primary"
							inset
							hide-details
						/>
					</v-form>
				</v-card-text>
				<v-divider />
				<v-card-actions class="pa-4 justify-end ga-2">
					<v-btn variant="outlined" @click="editingQuestion = undefined"
						>取消</v-btn
					>
					<v-btn color="primary" :loading="saving" @click="saveQuestion">
						{{ editingQuestion ? '保存修改' : '创建问题' }}
					</v-btn>
				</v-card-actions>
			</template>

			<template v-else>
				<v-card-text class="pa-6">
					<div class="question-toolbar d-flex flex-wrap align-center ga-3 mb-3">
						<v-text-field
							v-model="searchKeyword"
							prepend-inner-icon="mdi-magnify"
							label="搜索问题"
							placeholder="输入问题关键词"
							variant="outlined"
							density="compact"
							clearable
							hide-details
							class="question-search"
						/>
						<v-select
							v-model="statusFilter"
							:items="statusOptions"
							label="状态"
							variant="outlined"
							density="compact"
							hide-details
							class="question-status-filter"
						/>
						<v-spacer />
						<v-btn
							color="primary"
							prepend-icon="mdi-plus"
							@click="openCreateForm"
						>
							新增问题
						</v-btn>
					</div>
					<div class="text-body-2 text-medium-emphasis mb-4">
						{{ questions.length }} 个问题，{{ activeCount }} 个已启用
					</div>
					<v-alert v-if="loadError" type="error" variant="tonal" class="mb-4">
						{{ loadError }}
					</v-alert>
					<v-data-table
						:headers="headers"
						:items="filteredQuestions"
						:loading="loading"
						:item-value="(item) => item.id ?? item.question"
						:items-per-page="8"
						hide-default-footer
						class="question-table rounded-lg border"
						no-data-text="暂无预设问题"
					>
						<template #item.question="{ item }">
							<div class="question-cell">{{ item.question }}</div>
						</template>
						<template #item.isActive="{ item }">
							<v-chip
								size="small"
								:color="item.isActive ? 'success' : 'grey'"
								variant="tonal"
							>
								{{ item.isActive ? '已启用' : '已停用' }}
							</v-chip>
						</template>
						<template #item.actions="{ item }">
							<div class="d-flex justify-end ga-1">
								<v-btn
									variant="text"
									size="small"
									aria-label="编辑问题"
									@click="openEditForm(item)"
								>
									<v-icon icon="mdi-pencil-outline" size="20" />
									<v-tooltip activator="parent" location="top">编辑</v-tooltip>
								</v-btn>
								<v-btn
									variant="text"
									size="small"
									color="error"
									aria-label="删除问题"
									@click="confirmDelete(item)"
								>
									<v-icon icon="mdi-delete-outline" size="20" />
									<v-tooltip activator="parent" location="top">删除</v-tooltip>
								</v-btn>
							</div>
						</template>
						<template #loading>
							<v-skeleton-loader type="table-row@4" />
						</template>
						<template #no-data>
							<div class="text-center py-10">
								<v-icon
									icon="mdi-comment-question-outline"
									size="36"
									color="blue-grey-lighten-2"
								/>
								<div class="text-body-1 font-weight-medium mt-3">
									{{ questions.length ? '没有匹配的问题' : '还没有预设问题' }}
								</div>
								<v-btn
									class="mt-3"
									variant="outlined"
									prepend-icon="mdi-plus"
									@click="openCreateForm"
								>
									新增问题
								</v-btn>
							</div>
						</template>
					</v-data-table>
				</v-card-text>
				<v-divider />
				<v-card-actions class="px-6 py-4 justify-end">
					<v-btn variant="text" @click="closeDialog">关闭</v-btn>
				</v-card-actions>
			</template>
		</v-card>
	</v-dialog>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import presetQuestionService, {
	type PresetQuestion,
} from '~/services/presetQuestion';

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
const questions = ref<PresetQuestion[]>([]);
const loading = ref(false);
const saving = ref(false);
const loadError = ref('');
const searchKeyword = ref('');
const statusFilter = ref<'全部' | '已启用' | '已停用'>('全部');
const formRef = ref();
const editingQuestion = ref<PresetQuestion | null | undefined>(undefined);
const form = ref({ question: '', isActive: true });
let requestVersion = 0;

const headers = [
	{ title: '问题内容', key: 'question', sortable: false },
	{ title: '状态', key: 'isActive', width: '110px', sortable: false },
	{
		title: '操作',
		key: 'actions',
		width: '120px',
		align: 'end' as const,
		sortable: false,
	},
];
const questionRules = [
	(value: string) => Boolean(value?.trim()) || '请输入问题内容',
];
const statusOptions = ['全部', '已启用', '已停用'];
const activeCount = computed(
	() => questions.value.filter((question) => question.isActive).length,
);
const filteredQuestions = computed(() => {
	const keyword = searchKeyword.value.trim().toLocaleLowerCase();
	return questions.value.filter((question) => {
		const matchesKeyword = question.question
			.toLocaleLowerCase()
			.includes(keyword);
		const matchesStatus =
			statusFilter.value === '全部' ||
			(statusFilter.value === '已启用' && question.isActive) ||
			(statusFilter.value === '已停用' && !question.isActive);
		return matchesKeyword && matchesStatus;
	});
});

watch(
	() => [props.modelValue, props.agentId] as const,
	async ([opened]) => {
		if (opened) await loadQuestions();
	},
	{ immediate: true },
);

async function loadQuestions() {
	const version = ++requestVersion;
	questions.value = [];
	loadError.value = '';
	loading.value = true;
	try {
		const result = await presetQuestionService.list(props.agentId);
		if (version === requestVersion) questions.value = result;
	} catch (error) {
		if (version === requestVersion) {
			loadError.value = '加载预设问题失败，请检查服务连接后重试。';
			console.error('加载预设问题失败:', error);
		}
	} finally {
		if (version === requestVersion) loading.value = false;
	}
}

function openCreateForm() {
	editingQuestion.value = null;
	form.value = { question: '', isActive: true };
}

function openEditForm(question: PresetQuestion) {
	editingQuestion.value = question;
	form.value = {
		question: question.question,
		isActive: question.isActive ?? true,
	};
}

function closeDialog() {
	editingQuestion.value = undefined;
	searchKeyword.value = '';
	statusFilter.value = '全部';
	dialog.value = false;
}

async function saveQuestion() {
	const validation = await formRef.value?.validate();
	if (!validation?.valid) return;
	const question = form.value.question.trim();
	saving.value = true;
	try {
		if (editingQuestion.value?.id) {
			await presetQuestionService.update(
				props.agentId,
				editingQuestion.value.id,
				{
					question,
					isActive: form.value.isActive,
				},
			);
		} else {
			await presetQuestionService.create(props.agentId, {
				question,
				isActive: form.value.isActive,
			});
		}
		$tip(editingQuestion.value ? '预设问题已更新' : '预设问题已创建');
		editingQuestion.value = undefined;
		await loadQuestions();
	} catch (error) {
		console.error('保存预设问题失败:', error);
		$tip('保存预设问题失败，请重试', {
			icon: 'mdi-alert-circle',
			color: 'error',
		});
	} finally {
		saving.value = false;
	}
}

function confirmDelete(question: PresetQuestion) {
	if (!question.id) return;
	showConfirm({
		title: '删除预设问题',
		message: '确定删除这条预设问题吗？此操作不可撤销。',
		icon: 'mdi-alert-circle-outline',
		confirmText: '确认删除',
		onConfirm: async () => {
			try {
				await presetQuestionService.delete(props.agentId, question.id!);
				questions.value = questions.value.filter(
					(item) => item.id !== question.id,
				);
				$tip('预设问题已删除');
			} catch (error) {
				console.error('删除预设问题失败:', error);
				$tip('删除预设问题失败，请重试', {
					icon: 'mdi-alert-circle',
					color: 'error',
				});
			}
		},
	});
}
</script>

<style scoped>
.question-table {
	background: #fff;
}

.question-search {
	flex: 1 1 280px;
	max-width: 420px;
}

.question-status-filter {
	flex: 0 1 160px;
}

.question-cell {
	max-width: 680px;
	padding: 12px 0;
	white-space: normal;
	line-height: 1.55;
	word-break: break-word;
}

@media (max-width: 600px) {
	.question-search,
	.question-status-filter {
		flex-basis: 100%;
		max-width: none;
	}
}
</style>
