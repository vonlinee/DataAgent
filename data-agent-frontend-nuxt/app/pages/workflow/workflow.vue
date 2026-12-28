<script setup lang="ts">
/* eslint-disable @typescript-eslint/no-explicit-any */
import { onBeforeUnmount, onMounted, ref, shallowRef } from 'vue';
import { useRoute } from 'vue-router';
import { Graph, Shape } from '@antv/x6';
import agentService from '~/services/agent';
import WorkflowNodePalette from '~/components/workflow/WorkflowNodePalette.vue';
import WorkflowNodeInspector from '~/components/workflow/WorkflowNodeInspector.vue';
import { installDefaultPlugins } from '~/pages/workflow/-graph-util';
import type { WorkflowGraphGraph } from '~/pages/workflow/-workflow-graph';

const route = useRoute();
const agentId = Number(route.params.id);
const container = ref<HTMLElement | null>(null);

// 画布实例
const graph = shallowRef<Graph | null>(null);
const saving = ref(false);
const message = ref('');
const selectedNode = ref<Record<string, any> | null>(null);
const inspectorOpen = ref(false);

/**
 * 渲染后端保存到Graph
 * @param data
 */
const render = (data: WorkflowGraphGraph) => {
	const nodes = (data.nodes || []).map((n: any) => ({
		id: n.id,
		shape: 'rect',
		x: n.x ?? n.position?.x ?? 80,
		y: n.y ?? n.position?.y ?? 180,
		width: 180,
		height: 64,
		label: n.label || n.id,
		data: { kind: n.kind || n.type || 'step', config: n.config || {} },
		attrs: {
			body: { rx: 10, ry: 10, fill: '#eff6ff', stroke: '#2563eb' },
			label: { fill: '#0f172a', fontSize: 14 },
		},
	}));
	// 从JSON对象还原整个Graph
	const jsonGraph = { nodes, edges: data.edges || [] };
	console.log(jsonGraph);
	graph.value?.fromJSON(jsonGraph);
	if (nodes.length) {
		graph.value?.zoomToFit({ padding: 40, maxScale: 1 });
	}
};

/**
 * 加载工作流节点
 */
const load = async () => {
	try {
		const stored = await agentService.getWorkflowGraph(agentId);
		if (stored.nodes?.length) {
			render(stored);
			return;
		}
	} catch {
		message.value = '关系表读取失败，尝试默认工作流';
	}
	const json = await agentService.getWorkflow(agentId);
	if (json) {
		try {
			const saved = JSON.parse(json);
			if (saved.nodes?.length) {
				render(saved);
				return;
			}
		} catch {
			message.value = '已保存的工作流 JSON 无效';
		}
	}
	const data = await agentService.getDefaultWorkflowGraph();
	console.log(data);
	try {
		render(data);
	} catch (error) {
		console.error(error);
		return;
	}
	await save();
	message.value = '已初始化 NL2SQL 默认工作流';
};
const zoomIn = () => graph.value?.zoom(0.15);
const zoomOut = () => graph.value?.zoom(-0.15);
const fit = () => graph.value?.centerContent();
const deleteSelectedNode = () => {
	const id = selectedNode.value?.id;
	if (!id) return;
	graph.value?.getCellById(id)?.remove();
	selectedNode.value = null;
	inspectorOpen.value = false;
};
const addPaletteNode = (type: string, label: string) => {
	if (!graph.value) return;
	graph.value.addNode({
		id: `${type}-${Date.now()}`,
		shape: 'rect',
		x: 180,
		y: 160,
		width: 180,
		height: 64,
		label,
		data: { kind: type, config: {} },
		attrs: { body: { rx: 10, ry: 10, fill: '#eff6ff', stroke: '#2563eb' } },
	});
};
const handleCanvasDrop = (event: DragEvent) => {
	event.preventDefault();
	const payload = event.dataTransfer?.getData('text/plain');
	if (!payload || !container.value || !graph.value) return;
	try {
		const node = JSON.parse(payload) as { type: string; label: string };
		const point = graph.value.clientToLocal({
			x: event.clientX,
			y: event.clientY,
		});
		graph.value.addNode({
			id: `${node.type}-${Date.now()}`,
			shape: 'rect',
			x: point.x - 90,
			y: point.y - 32,
			width: 180,
			height: 64,
			label: node.label,
			data: { kind: node.type, config: {} },
			attrs: { body: { rx: 10, ry: 10, fill: '#eff6ff', stroke: '#2563eb' } },
		});
	} catch {
		message.value = '无法读取拖拽的节点';
	}
};
const addStep = () => addPaletteNode('step', '处理节点');
const save = async () => {
	if (!graph.value) return;
	saving.value = true;
	try {
		const json: any = graph.value.toJSON();
		const workflow = {
			nodes: (json.nodes || []).map((n: any) => ({
				id: n.id,
				label: n.attrs?.label?.text || n.label,
				x: n.position?.x,
				y: n.position?.y,
				type: n.data?.kind,
				config: n.data?.config || {},
			})),
			edges: (json.edges || []).map((e: any) => ({
				id: e.id,
				source: e.source?.cell || e.source,
				target: e.target?.cell || e.target,
				type: e.data?.type || 'conditional',
				condition: e.data?.condition || '',
			})),
		};
		await agentService.saveWorkflowGraph(agentId, workflow);
		await agentService.saveWorkflow(agentId, JSON.stringify(workflow));
		message.value = '已保存';
	} finally {
		saving.value = false;
	}
};
onMounted(() => {
	if (!container.value) return;
	graph.value = new Graph({
		container: container.value,
		grid: 10,
		autoResize: true,
		// 通过 panning 和 mousewheel 配置来实现拖拽、缩放
		panning: {
			enabled: true,
		},
		mousewheel: {
			enabled: true,
			factor: 1.2,
			global: false,
		},
		connecting: {
			router: 'manhattan',
			connector: 'rounded',
			allowBlank: false,
			createEdge: () =>
				new Shape.Edge({
					attrs: { line: { stroke: '#64748b', targetMarker: 'classic' } },
				}),
		},
	});
	graph.value.on('node:click', ({ node }) => {
		selectedNode.value = {
			id: node.id,
			label: node.getAttrByPath('label/text'),
			...node.getData(),
		};
		inspectorOpen.value = true;
	});

	installDefaultPlugins(graph.value);

	// graph.value.bindKey(['backspace', 'delete'], deleteSelectedNode);
	load();
});

onBeforeUnmount(() => graph.value?.dispose());
</script>
<template>
	<div class="workflow-page">
		<div class="toolbar">
			<div>
				<h1>Agent Flow · Agent #{{ agentId }}</h1>
			</div>
			<div class="actions">
				<span class="message">{{ message }}</span
				><v-btn
					icon="mdi-magnify-plus-outline"
					variant="text"
					@click="zoomIn"
				/><v-btn
					icon="mdi-magnify-minus-outline"
					variant="text"
					@click="zoomOut"
				/><v-btn
					icon="mdi-fit-to-page-outline"
					variant="text"
					@click="fit"
				/><v-btn variant="outlined" @click="addStep">添加节点</v-btn
				><v-btn color="primary" :loading="saving" @click="save"
					>保存工作流</v-btn
				>
			</div>
		</div>
		<div class="workspace">
			<WorkflowNodePalette @add="addPaletteNode" />
			<!-- 画布容器 -->
			<div
				ref="container"
				class="canvas"
				@dragover.capture.prevent
				@drop.capture="handleCanvasDrop"
			/>
			<v-navigation-drawer
				v-model="inspectorOpen"
				location="right"
				temporary
				width="360"
			>
				<WorkflowNodeInspector
					:node="selectedNode"
					@close="inspectorOpen = false"
					@delete="deleteSelectedNode"
					@update="
						(value) => {
							if (selectedNode) {
								selectedNode = { ...selectedNode, ...value };
								const cell = graph?.getCellById(selectedNode.id);
								if (cell) {
									if (value.label)
										cell.setAttrs({ label: { text: value.label } });
									if (value.config)
										cell.setData({ ...cell.getData(), config: value.config });
								}
							}
						}
					"
				/>
			</v-navigation-drawer>
		</div>
	</div>
</template>
<style scoped>
.workflow-page {
	height: calc(100vh - 64px);
	padding: 24px;
	background: #f8fafc;
}
.toolbar {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16px;
}
h1 {
	margin: 0;
	font-size: 22px;
}
p {
	margin: 6px 0;
	color: #64748b;
}
.actions {
	display: flex;
	align-items: center;
	gap: 10px;
}
.message {
	color: #16a34a;
}
.workspace {
	display: flex;
	height: calc(100% - 76px);
	border: 1px solid #e2e8f0;
	border-radius: 12px;
	background: #fff;
	overflow: hidden;
}
.canvas {
	flex: 1;
	min-width: 0;
}
</style>
