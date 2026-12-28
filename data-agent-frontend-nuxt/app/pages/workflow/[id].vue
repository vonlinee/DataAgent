<template>
	<div class="workflow-editor">
		<!-- 顶部工具栏 -->
		<div class="toolbar">
			<div class="toolbar-left">
				<button class="btn" :disabled="!canUndo" @click="undo">↶ 撤销</button>
				<button class="btn" :disabled="!canRedo" @click="redo">↷ 重做</button>
				<span class="separator" />
				<button class="btn" @click="zoomOut">−</button>
				<span class="zoom-info">{{ zoomPercent }}%</span>
				<button class="btn" @click="zoomIn">+</button>
				<button class="btn" @click="fitView">适应</button>
				<span class="separator" />
				<button class="btn" @click="exportPNG">导出图片</button>
				<button class="btn" @click="exportJSON">导出JSON</button>
				<button class="btn" @click="triggerImport">导入JSON</button>
				<button class="btn" :disabled="isSavingWorkflow" @click="saveWorkflowNow">
					{{ isSavingWorkflow ? '保存中…' : '保存工作流' }}
				</button>
			</div>
			<div class="toolbar-right">
				<label class="autosave-toggle">
					<input v-model="autoSaveEnabled" type="checkbox" />
					<span>自动保存</span>
				</label>
				<span class="edge-hint">选中连线后拖动线段调整折点</span>
				<span class="status">{{ nodeCount }} 节点 · {{ edgeCount }} 连线</span>
			</div>
		</div>

		<!-- 主体区域 -->
		<div class="main-body">
			<!-- 左侧节点库 -->
			<div ref="stencilContainerRef" class="stencil-panel" />

			<!-- 中间画布 -->
			<div class="canvas-wrapper">
				<div ref="graphContainerRef" class="graph-container" />

				<!-- 右键菜单 -->
				<div
					v-show="contextMenu.visible"
					class="context-menu"
					:style="{ left: contextMenu.x + 'px', top: contextMenu.y + 'px' }"
					@click.stop
				>
					<div class="menu-item" @click="onMenuEdit">✏️ 编辑</div>
					<div class="menu-item" @click="onMenuCopy">📋 复制</div>
					<div class="menu-item danger" @click="onMenuDelete">🗑 删除</div>
				</div>

				<!-- 缩略图小地图 -->
				<div ref="minimapContainerRef" class="minimap-container" />
			</div>

			<!-- ★ 右侧抽屉式属性面板 -->
			<transition name="drawer-slide">
				<div v-show="selectedCell" class="property-drawer">
					<div class="drawer-header">
						<span class="drawer-title">节点属性</span>
						<button class="drawer-close" @click="closeDrawer">✕</button>
					</div>

					<div v-if="selectedCellData" class="drawer-body">
						<!-- 基础属性区 -->
						<div class="section-title">基础信息</div>
						<div class="form-group">
							<label>节点名称</label>
							<input
								v-model="selectedCellData.label"
								class="form-input"
								placeholder="输入节点名称"
								@input="onLabelChange"
							/>
						</div>
						<div v-if="selectedCellData.type" class="form-group">
							<label>节点类型</label>
							<input
								:value="typeDisplayName(selectedCellData.type)"
								readonly
								class="form-input readonly"
							/>
						</div>

						<!-- 样式属性区 -->
						<div class="section-title">外观样式</div>
						<div class="form-group">
							<label>填充颜色</label>
							<div class="color-row">
								<input
									v-model="selectedCellData.fill"
									type="color"
									class="form-color"
									@input="onStyleChange"
								/>
								<input
									v-model="selectedCellData.fill"
									class="form-input color-text"
									@input="onStyleChange"
								/>
							</div>
						</div>
						<div class="form-group">
							<label>边框颜色</label>
							<div class="color-row">
								<input
									v-model="selectedCellData.stroke"
									type="color"
									class="form-color"
									@input="onStyleChange"
								/>
								<input
									v-model="selectedCellData.stroke"
									class="form-input color-text"
									@input="onStyleChange"
								/>
							</div>
						</div>
						<div class="form-group">
							<label>边框宽度</label>
							<input
								v-model.number="selectedCellData.strokeWidth"
								type="number"
								min="1"
								max="10"
								class="form-input"
								@input="onStyleChange"
							/>
						</div>
						<div class="form-group">
							<label>圆角 (rx/ry)</label>
							<input
								v-model.number="selectedCellData.rx"
								type="number"
								min="0"
								max="50"
								class="form-input"
								@input="onStyleChange"
							/>
						</div>

						<!-- 自定义业务数据区 -->
						<div class="section-title">节点数据</div>
						<component
							:is="workflowNodeConfigComponent(selectedCellData.type)"
							:config="selectedCellData.config"
							@update:config="onConfigChange"
						/>

						<!-- 操作按钮 -->
						<div class="drawer-actions">
							<button class="btn-action primary" @click="applyChanges">
								应用更改
							</button>
							<button class="btn-action" @click="resetChanges">重置</button>
						</div>
					</div>

					<div v-else class="drawer-empty">点击节点查看属性</div>
				</div>
			</transition>

			<!-- ★ 抽屉遮罩层（仅小屏可用，大屏下抽屉不遮挡画布） -->
			<div v-show="false" class="drawer-overlay" @click="closeDrawer" />
		</div>

		<!-- 隐藏的文件输入 -->
		<input
			ref="fileInputRef"
			type="file"
			accept=".json"
			class="hidden-input"
			@change="onFileSelected"
		/>
	</div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, shallowRef } from 'vue';
import { workflowNodeConfigComponent } from '~/components/workflow/node-config';
import agentService from '~/services/agent';
import {
	Clipboard,
	Export,
	Graph,
	History,
	Keyboard,
	MiniMap,
	Scroller,
	Selection,
	Snapline,
	Stencil,
	Transform,
} from '@antv/x6';

// ========================================
// 响应式状态
// ========================================
const graphContainerRef = ref(null);
const stencilContainerRef = ref(null);
const minimapContainerRef = ref(null);
const fileInputRef = ref(null);

const graphInstance = shallowRef(null);
let stencilInstance = null;
const agentId = Number(useRoute().params.id);
let saveTimer = null;
let isLoadingWorkflow = false;
const autoSaveEnabled = ref(false);
const isSavingWorkflow = ref(false);

const canUndo = ref(false);
const canRedo = ref(false);
const zoomPercent = ref(100);
const nodeCount = ref(0);
const edgeCount = ref(0);

const selectedCell = ref(null);
const selectedCellData = ref(null);
// 保存节点原始数据的快照，用于"重置"功能
let selectedCellSnapshot = null;

const contextMenu = reactive({
	visible: false,
	x: 0,
	y: 0,
	targetNode: null,
});

// 节点类型显示名称映射
const typeMap = {
	start: '开始节点',
	end: '结束节点',
	llm: 'LLM 模型',
	extractor: '数据提取',
	retriever: '知识检索',
	tool: '工具调用',
	code: '代码执行',
	condition: '条件判断',
	loop: '循环节点',
	parallel: '并行节点',
	wait: '等待节点',
	intent_recognition: '意图识别',
	evidence_recall: '证据召回',
	query_enhance: '问题增强',
	schema_recall: 'Schema 召回',
	table_relation: '表关系分析',
	feasibility_assessment: '可行性评估',
	planner: '计划生成',
	plan_executor: '计划执行',
	python_generate: 'Python 生成',
	python_execute: 'Python 执行',
	python_analyze: 'Python 分析',
	report_generator: '报告生成',
	semantic_consistency: '语义一致性校验',
	sql_generate: 'SQL 生成',
	sql_execute: 'SQL 执行',
	human_feedback: '人工审核',
};
function typeDisplayName(type) {
	return typeMap[type] || type || '未知';
}

// 默认业务数据模板
// ========================================
// 端口配置工厂
// ========================================
function makePortGroups(stroke) {
	return {
		groups: {
			in: {
				position: 'left',
				attrs: {
					circle: {
						r: 6,
						magnet: true,
						stroke,
						fill: '#fff',
						strokeWidth: 2,
						style: { visibility: 'hidden' },
					},
				},
			},
			out: {
				position: 'right',
				attrs: {
					circle: {
						r: 6,
						magnet: true,
						stroke,
						fill: '#fff',
						strokeWidth: 2,
						style: { visibility: 'hidden' },
					},
				},
			},
		},
	};
}

function makePortItems() {
	return [
		{ id: 'port-in', group: 'in' },
		{ id: 'port-out', group: 'out' },
	];
}

// ========================================
// 普通矩形节点配置工厂
// ========================================
function makeNodeConfig(label, fill, stroke, type) {
	return {
		shape: 'rect',
		width: 180,
		height: 44,
		label,
		attrs: {
			body: { fill, stroke, strokeWidth: 1, rx: 8, ry: 8 },
			label: { fontSize: 13, fill: '#333' },
		},
		data: { type, config: {} },
		ports: {
			...makePortGroups(stroke),
			items: makePortItems(),
		},
	};
}

// ========================================
// 显示/隐藏节点上所有端口
// ========================================
function showPorts(node, visible) {
	const ports = node.getPorts();
	for (const port of ports) {
		node.portProp(
			port.id,
			'attrs/circle/style/visibility',
			visible ? 'visible' : 'hidden',
		);
	}
}

// ========================================
// 初始化 Graph
// ========================================
function initGraph() {
	const graph = new Graph({
		container: graphContainerRef.value,
		background: { color: '#F2F7FA' },
		grid: { visible: true, size: 10, type: 'dot' },
		autoResize: true,
		async: false,
		mousewheel: {
			enabled: true,
			zoomAtMousePosition: true,
			minScale: 0.2,
			maxScale: 4,
		},
		panning: {
			enabled: true,
			eventTypes: ['leftMouseDown', 'rightMouseDown'],
		},
		connecting: {
			allowBlank: false,
			allowLoop: false,
			router: {
				name: 'manhattan',
				args: {
					padding: 20,
					startDirections: ['right'],
					endDirections: ['left'],
				},
			},
			connector: 'rounded',
			createEdge() {
				return this.createEdge({
					attrs: {
						line: {
							stroke: '#5F95FF',
							strokeWidth: 2,
							targetMarker: 'classic',
						},
					},
				});
			},
		},
		highlighting: {
			magnetAvailable: {
				name: 'stroke',
				args: { attrs: { fill: '#fff', stroke: '#31d0c6', strokeWidth: 2 } },
			},
			magnetAdsorbed: {
				name: 'stroke',
				args: { attrs: { fill: '#fff', stroke: '#1890ff', strokeWidth: 2 } },
			},
		},
	});

	// 注册插件
	graph.use(new Scroller({ enabled: true, pannable: true }));
	graph.use(
		new Selection({
			enabled: true,
			// 是否启用 rubberband 选择
			rubberband: true,
			// 是否显示节点选择框
			showNodeSelectionBox: false,
			// 是否允许多选
			multiple: true,
			// 多选修饰键
			modifiers: ['ctrl', 'meta'],
		}),
	);
	// Snapline 插件可以使节点在拖动过程中显示与其他节点的对齐线
	graph.use(
		new Snapline({
			enabled: true,
			tolerance: 10,
			sharp: true,
			resizing: true,
		}),
	);
	graph.use(new History({ enabled: true }));
	graph.use(new Clipboard({ enabled: true }));
	graph.use(new Keyboard({ enabled: true, global: false }));
	graph.use(new Export());
	graph.use(
		new MiniMap({
			enabled: true,
			container: minimapContainerRef.value,
			width: 200,
			height: 140,
			padding: 10,
		}),
	);
	graph.use(
		new Transform({
			resizing: {
				enabled: true,
				minWidth: 60,
				minHeight: 30,
				maxWidth: 400,
				maxHeight: 200,
			},
		}),
	);

	graphInstance.value = graph;

	// ---- 鼠标 hover 节点 → 显示连接点 ----
	graph.on('node:mouseenter', ({ node }) => {
		showPorts(node, true);
	});
	graph.on('node:mouseleave', ({ node }) => {
		showPorts(node, false);
	});

	// ---- 点击连线后显示可拖动的折点 ----
	let activeEdge = null;
	graph.on('edge:click', ({ edge }) => {
		if (activeEdge && activeEdge !== edge) activeEdge.removeTools();
		activeEdge = edge;
		edge.addTools([
			{ name: 'vertices' },
			{
				name: 'button-remove',
				args: { distance: '50%', offset: { x: 0, y: 0 } },
			},
		]);
	});

	// ---- ★ 点击节点 → 打开抽屉面板 ----
	graph.on('node:click', ({ node }) => {
		selectedCell.value = node;
		loadNodeData(node);
	});

	// ---- 选中变化 → 同步抽屉 ----
	graph.on('selection:changed', ({ selected }) => {
		if (selected && selected.length > 0) {
			const cell = selected[0];
			if (cell.isNode()) {
				if (selectedCell.value !== cell) {
					selectedCell.value = cell;
					loadNodeData(cell);
				}
			} else {
				// 选中了边 → 关闭抽屉
				selectedCell.value = null;
				selectedCellData.value = null;
			}
		} else {
			selectedCell.value = null;
			selectedCellData.value = null;
		}
	});

	// ---- 右键菜单 ----
	graph.on('node:contextmenu', ({ node, e }) => {
		e.preventDefault();
		contextMenu.x = e.clientX;
		contextMenu.y = e.clientY;
		contextMenu.targetNode = node;
		contextMenu.visible = true;
		graph.select(node);
	});

	// ---- 双击编辑文本 ----
	graph.on('node:dblclick', ({ node }) => {
		node.addTools({ name: 'editor' });
	});

	// ---- 空白区点击 → 关闭抽屉 ----
	graph.on('blank:click', () => {
		contextMenu.visible = false;
		selectedCell.value = null;
		selectedCellData.value = null;
		if (activeEdge) {
			activeEdge.removeTools();
			activeEdge = null;
		}
	});

	// ---- 历史事件 ----
	graph.on('history:change', () => {
		canUndo.value = graph.canUndo();
		canRedo.value = graph.canRedo();
	});

	// ---- 增删统计 ----
	graph.on('cell:added', updateStats);
	graph.on('cell:removed', updateStats);
	graph.on('node:change:*', scheduleSave);
	graph.on('edge:change:*', scheduleSave);
	graph.on('cell:added', scheduleSave);
	graph.on('cell:removed', scheduleSave);

	// ---- 初始节点 ----
	graph.centerContent();
}

async function loadWorkflow() {
	const graph = graphInstance.value;
	if (!graph || !Number.isInteger(agentId) || agentId <= 0) {
		if (graph) createStartEndNodes(graph);
		return;
	}

	isLoadingWorkflow = true;
	try {
		const definition = await agentService.getWorkflow(agentId);
		const saved = typeof definition === 'string' ? JSON.parse(definition) : definition;

		if (Array.isArray(saved?.cells)) {
			graph.fromJSON(saved);
			graph.centerContent();
		} else if (Array.isArray(saved?.nodes) && Array.isArray(saved?.edges)) {
			graph.fromJSON(toGraphData(saved));
			graph.centerContent();
		} else {
			createStartEndNodes(graph);
			graph.centerContent();
		}
	} catch (error) {
		console.error('加载工作流配置失败，使用默认配置', error);
		createStartEndNodes(graph);
		graph.centerContent();
	} finally {
		isLoadingWorkflow = false;
		updateStats();
	}
}

function toGraphData(workflow) {
	const nodes = workflow.nodes.map((node) => ({
		id: node.id,
		shape: node.id === '__START__' ? 'circle' : 'rect',
		x: node.x,
		y: node.y,
		width: node.id === '__START__' ? 80 : 180,
		height: node.id === '__START__' ? 80 : 44,
		label: node.label,
		attrs: {
			body: {
				fill: node.id === '__START__' ? '#d9f7be' : '#e6f7ff',
				stroke: node.id === '__START__' ? '#52c41a' : '#1890ff',
				strokeWidth: node.id === '__START__' ? 2 : 1,
				rx: node.id === '__START__' ? 40 : 8,
				ry: node.id === '__START__' ? 40 : 8,
			},
			label: { fontSize: 13, fill: '#333' },
		},
		data: { type: node.type, config: node.config || {} },
		ports: {
			...makePortGroups(node.id === '__START__' ? '#52c41a' : '#1890ff'),
			items: makePortItems(),
		},
	}));
	const edges = workflow.edges.map((edge) => ({
		id: edge.id,
		shape: 'edge',
		source: { cell: edge.source, port: 'port-out' },
		target: { cell: edge.target, port: 'port-in' },
		router: {
			name: 'manhattan',
			args: {
				padding: 20,
				startDirections: ['right'],
				endDirections: ['left'],
			},
		},
		connector: { name: 'rounded', args: { radius: 8 } },
		attrs: {
			line: { stroke: '#5F95FF', strokeWidth: 2, targetMarker: 'classic' },
		},
	}));
	return { cells: [...nodes, ...edges] };
}

function scheduleSave() {
	if (
		!autoSaveEnabled.value ||
		isLoadingWorkflow ||
		!Number.isInteger(agentId) ||
		agentId <= 0
	)
		return;
	if (saveTimer) clearTimeout(saveTimer);
	saveTimer = setTimeout(async () => {
		await saveWorkflowNow();
	}, 500);
}

async function saveWorkflowNow() {
	if (!Number.isInteger(agentId) || agentId <= 0 || isSavingWorkflow.value) return;
	if (saveTimer) {
		clearTimeout(saveTimer);
		saveTimer = null;
	}
	isSavingWorkflow.value = true;
	try {
		await agentService.saveWorkflow(
			agentId,
			JSON.stringify(graphInstance.value.toJSON()),
		);
	} catch (error) {
		console.error('保存工作流配置失败', error);
	} finally {
		isSavingWorkflow.value = false;
	}
}

// ========================================
// 从节点加载数据到抽屉面板
// ========================================
function loadNodeData(node) {
	const data = node.getData() || {};
	const { type = '', config, ...legacyConfig } = data;
	const label = node.attr('text/text') || '';
	const fill = node.attr('body/fill') || '#ffffff';
	const stroke = node.attr('body/stroke') || '#8f8f8f';
	const strokeWidth = node.attr('body/strokeWidth') || 1;
	const rx = node.attr('body/rx') || 0;

	const panelData = {
		label,
		fill,
		stroke,
		strokeWidth,
		rx,
		type,
		config: config || legacyConfig,
	};

	selectedCellData.value = panelData;

	// 保存快照用于"重置"功能
	selectedCellSnapshot = JSON.parse(JSON.stringify(panelData));
}

// ========================================
// 创建开始 / 结束节点
// ========================================
function createStartEndNodes(graph) {
	graph.addNode({
		shape: 'circle',
		x: 80,
		y: 120,
		width: 80,
		height: 80,
		label: '开始',
		attrs: {
			body: { fill: '#d9f7be', stroke: '#52c41a', strokeWidth: 2 },
			label: { fontSize: 14, fill: '#333' },
		},
		data: { type: 'start' },
		ports: { ...makePortGroups('#52c41a'), items: makePortItems() },
	});

	graph.addNode({
		shape: 'circle',
		x: 480,
		y: 120,
		width: 80,
		height: 80,
		label: '结束',
		attrs: {
			body: { fill: '#ffccc7', stroke: '#ff4d4f', strokeWidth: 2 },
			label: { fontSize: 14, fill: '#333' },
		},
		data: { type: 'end' },
		ports: { ...makePortGroups('#ff4d4f'), items: makePortItems() },
	});
}

// ========================================
// 初始化 Stencil 节点库
// ========================================
async function initStencil() {
	const graph = graphInstance.value;

	stencilInstance = new Stencil({
		title: '节点库',
		target: graph,
		stencilGraphWidth: 220,
		collapsable: false,
		search: true,
		placeholder: '搜索节点...',
		groups: [{ name: 'agents', title: '工作流节点', collapsed: false }],
		layoutOptions: {
			columns: 1,
			columnWidth: 200,
			rowHeight: 56,
			dx: 10,
			dy: 10,
		},
	});
	graph.use(stencilInstance);
	stencilContainerRef.value.appendChild(stencilInstance.container);

	try {
		const definitions = await agentService.listWorkflowNodes();
		const nodes = definitions.map((definition) =>
			graph.createNode(
				makeNodeConfig(definition.label, '#e6f7ff', '#1890ff', definition.type),
			),
		);
		stencilInstance.load(nodes, 'agents');
	} catch (error) {
		console.error('加载工作流节点库失败', error);
	}
}

// ========================================
// 键盘快捷键
// ========================================
function initKeyboard() {
	const graph = graphInstance.value;

	graph.bindKey('ctrl+z', () => graph.undo());
	graph.bindKey('ctrl+shift+z', () => graph.redo());
	graph.bindKey('ctrl+y', () => graph.redo());

	graph.bindKey('ctrl+c', () => {
		const cells = graph.getSelectedCells();
		if (cells.length) graph.copy(cells);
	});
	graph.bindKey('ctrl+v', () => {
		graph.paste({ offset: 20 });
	});

	graph.bindKey(['delete', 'backspace'], () => {
		const cells = graph.getSelectedCells();
		if (!cells.length) return;
		graph.removeCells(cells);
	});

	graph.bindKey('ctrl+a', () => {
		graph.select(graph.getCells());
	});

	graph.bindKey('up', () => moveNodes(0, -1));
	graph.bindKey('down', () => moveNodes(0, 1));
	graph.bindKey('left', () => moveNodes(-1, 0));
	graph.bindKey('right', () => moveNodes(1, 0));

	graph.bindKey('shift+up', () => moveNodes(0, -10));
	graph.bindKey('shift+down', () => moveNodes(0, 10));
	graph.bindKey('shift+left', () => moveNodes(-10, 0));
	graph.bindKey('shift+right', () => moveNodes(10, 0));
}

function moveNodes(dx, dy) {
	const graph = graphInstance.value;
	const selected = graph.getSelectedCells().filter((c) => c.isNode());
	if (!selected.length) return;

	graph.startBatch('move-nodes');
	selected.forEach((node) => {
		const pos = node.getPosition();
		node.setPosition(pos.x + dx, pos.y + dy);
	});
	graph.stopBatch('move-nodes');
}

// ========================================
// 统计
// ========================================
function updateStats() {
	const graph = graphInstance.value;
	if (!graph) return;
	nodeCount.value = graph.getNodes().length;
	edgeCount.value = graph.getEdges().length;
}

// ========================================
// 工具栏
// ========================================
function undo() {
	graphInstance.value.undo();
}
function redo() {
	graphInstance.value.redo();
}
function zoomIn() {
	graphInstance.value.zoom(0.1);
	updateZoom();
}
function zoomOut() {
	graphInstance.value.zoom(-0.1);
	updateZoom();
}
function fitView() {
	graphInstance.value.zoomToFit({ padding: 20, maxScale: 1 });
	updateZoom();
}
function updateZoom() {
	zoomPercent.value = Math.round(graphInstance.value.zoom() * 100);
}

function exportPNG() {
	graphInstance.value.toPNG(
		(dataUri) => {
			const a = document.createElement('a');
			a.href = dataUri;
			a.download = `workflow_${Date.now()}.png`;
			a.click();
		},
		{ padding: 20, backgroundColor: '#F2F7FA' },
	);
}

function exportJSON() {
	const data = graphInstance.value.toJSON();
	const jsonStr = JSON.stringify(data, null, 2);
	const blob = new Blob([jsonStr], { type: 'application/json' });
	const url = URL.createObjectURL(blob);
	const a = document.createElement('a');
	a.href = url;
	a.download = `workflow_${Date.now()}.json`;
	a.click();
	URL.revokeObjectURL(url);
}

function triggerImport() {
	fileInputRef.value.click();
}

function onFileSelected(e) {
	const file = e.target.files[0];
	if (!file) return;
	const reader = new FileReader();
	reader.onload = (event) => {
		try {
			const data = JSON.parse(event.target.result);
			const graph = graphInstance.value;
			graph.clearCells();
			graph.fromJSON(data);
			graph.centerContent();
			scheduleSave();
		} catch (err) {
			console.error('导入失败:', err);
		}
	};
	reader.readAsText(file);
	e.target.value = '';
}

// ========================================
// 右键菜单
// ========================================
function onMenuEdit() {
	const node = contextMenu.targetNode;
	if (node) {
		node.addTools({ name: 'editor' });
	}
	contextMenu.visible = false;
}

function onMenuCopy() {
	const node = contextMenu.targetNode;
	if (node) {
		const graph = graphInstance.value;
		graph.copy([node]);
		graph.paste({ offset: 30 });
	}
	contextMenu.visible = false;
}

function onMenuDelete() {
	const node = contextMenu.targetNode;
	if (node) {
		graphInstance.value.removeCell(node);
	}
	contextMenu.visible = false;
}

// ========================================
// ★ 抽屉面板：实时编辑
// ========================================

// 关闭抽屉
function closeDrawer() {
	selectedCell.value = null;
	selectedCellData.value = null;
	graphInstance.value?.cleanSelection();
}

// 标签实时更新
function onLabelChange() {
	if (!selectedCell.value || !selectedCellData.value) return;
	const graph = graphInstance.value;
	graph.startBatch('update-label');
	selectedCell.value.attr('text/text', selectedCellData.value.label);
	graph.stopBatch('update-label');
}

// 样式实时更新
function onStyleChange() {
	if (!selectedCell.value || !selectedCellData.value) return;
	const graph = graphInstance.value;
	const d = selectedCellData.value;
	graph.startBatch('update-style');
	selectedCell.value.attr({
		body: {
			fill: d.fill,
			stroke: d.stroke,
			strokeWidth: d.strokeWidth,
			rx: d.rx,
			ry: d.rx,
		},
	});
	graph.stopBatch('update-style');
}

// 节点类型配置实时更新
function onConfigChange(config) {
	if (!selectedCell.value || !selectedCellData.value) return;
	const graph = graphInstance.value;
	const d = selectedCellData.value;
	d.config = config;
	graph.startBatch('update-data');
	selectedCell.value.setData({
		type: d.type,
		config,
	});
	graph.stopBatch('update-data');
}

// 点击"应用更改"按钮 — 强制刷新一次完整属性
function applyChanges() {
	if (!selectedCell.value || !selectedCellData.value) return;
	const graph = graphInstance.value;
	const d = selectedCellData.value;
	graph.startBatch('apply-all');
	selectedCell.value.attr({
		text: { text: d.label },
		body: {
			fill: d.fill,
			stroke: d.stroke,
			strokeWidth: d.strokeWidth,
			rx: d.rx,
			ry: d.rx,
		},
	});
	selectedCell.value.setData({
		type: d.type,
		config: d.config,
	});
	graph.stopBatch('apply-all');
	// 更新快照
	selectedCellSnapshot = JSON.parse(JSON.stringify(d));
}

// 点击"重置"按钮 — 恢复到打开抽屉时的状态
function resetChanges() {
	if (!selectedCellSnapshot) return;
	selectedCellData.value = JSON.parse(JSON.stringify(selectedCellSnapshot));
	applyChanges();
}

// ========================================
// 全局事件
// ========================================
function onGlobalClick() {
	contextMenu.visible = false;
}

// ========================================
// 生命周期
// ========================================
onMounted(() => {
	initGraph();
	void initStencil();
	initKeyboard();
	void loadWorkflow();

	document.addEventListener('click', onGlobalClick);
	updateStats();
});

onBeforeUnmount(() => {
	if (saveTimer) clearTimeout(saveTimer);
	document.removeEventListener('click', onGlobalClick);
	if (graphInstance.value) {
		graphInstance.value.dispose();
		graphInstance.value = null;
	}
});
</script>

<style scoped>
.workflow-editor {
	display: flex;
	flex-direction: column;
	width: 100%;
	height: 100%;
	min-width: 0;
	min-height: 0;
	box-sizing: border-box;
	overflow: hidden;
	font-family:
		-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC',
		'Microsoft YaHei', sans-serif;
}

/* ───── 顶部工具栏 ───── */
.toolbar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	height: 48px;
	padding: 0 16px;
	background: #fff;
	border-bottom: 1px solid #e8e8e8;
	flex-shrink: 0;
	z-index: 10;
	margin-bottom: 16px;
}

.toolbar-left {
	display: flex;
	align-items: center;
	gap: 6px;
}

.toolbar-right {
	display: flex;
	align-items: center;
}

.btn {
	display: inline-flex;
	align-items: center;
	justify-content: center;
	height: 32px;
	min-width: 34px;
	padding: 0 12px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	background: #fff;
	cursor: pointer;
	font-size: 13px;
	color: #333;
	transition: all 0.2s;
}
.btn:hover {
	border-color: #40a9ff;
	color: #1890ff;
}
.btn:disabled {
	opacity: 0.4;
	cursor: not-allowed;
}

.separator {
	display: inline-block;
	width: 1px;
	height: 20px;
	background: #e8e8e8;
	margin: 0 6px;
}

.zoom-info {
	display: inline-block;
	min-width: 50px;
	text-align: center;
	font-size: 12px;
	color: #666;
}

.status {
	font-size: 12px;
	color: #999;
}

.edge-hint {
	margin-right: 16px;
	font-size: 12px;
	color: #64748b;
}

.autosave-toggle {
	display: inline-flex;
	align-items: center;
	gap: 6px;
	margin-right: 16px;
	font-size: 12px;
	color: #475569;
	white-space: nowrap;
}

.autosave-toggle input {
	accent-color: #1677ff;
}

/* ───── 主体区域 ───── */
.main-body {
	display: flex;
	flex: 1;
	overflow: hidden;
	position: relative;
	min-height: 0;
	height: auto;
	box-sizing: border-box;
	border: 1px solid #e2e8f0;
	border-radius: 12px;
	background: #f8fafc;
}

/* ───── 左侧 Stencil 面板 ───── */
.stencil-panel {
	/* 作为 antv/x6 中Stencil的包含块 */
	position: relative;
	width: 240px;
	flex-shrink: 0;
	background: #fff;
	border-right: 1px solid #e8e8e8;
	overflow: hidden;
}

/* ───── 中间画布 ───── */
.canvas-wrapper {
	flex: 1;
	position: relative;
	overflow: hidden;
}

.graph-container {
	width: 100%;
	height: 100%;
}

/* ───── 右键菜单 ───── */
.context-menu {
	position: fixed;
	z-index: 999;
	background: #fff;
	border: 1px solid #e8e8e8;
	border-radius: 8px;
	box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
	padding: 4px 0;
	min-width: 120px;
}

.menu-item {
	padding: 8px 16px;
	font-size: 13px;
	cursor: pointer;
	color: #333;
}
.menu-item:hover {
	background: #f0f7ff;
}
.menu-item.danger:hover {
	background: #fff1f0;
	color: #ff4d4f;
}

/* ───── 缩略图小地图 ───── */
.minimap-container {
	position: absolute;
	right: 12px;
	bottom: 12px;
	width: 200px;
	height: 140px;
	border: 1px solid #d9d9d9;
	border-radius: 8px;
	background: rgba(255, 255, 255, 0.92);
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
	overflow: hidden;
	z-index: 5;
}

/* ───── ★ 右侧抽屉式属性面板 ───── */
.property-drawer {
	width: 320px;
	flex-shrink: 0;
	background: #fff;
	border-left: 1px solid #e8e8e8;
	box-shadow: -4px 0 12px rgba(0, 0, 0, 0.06);
	overflow-y: auto;
	overflow-x: hidden;
	z-index: 20;
}

.drawer-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	height: 44px;
	padding: 0 16px;
	border-bottom: 1px solid #f0f0f0;
	position: sticky;
	top: 0;
	background: #fff;
	z-index: 1;
}

.drawer-title {
	font-size: 14px;
	font-weight: 600;
	color: #333;
}

.drawer-close {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 28px;
	height: 28px;
	border: none;
	border-radius: 6px;
	background: transparent;
	cursor: pointer;
	font-size: 14px;
	color: #999;
	transition: all 0.2s;
}
.drawer-close:hover {
	background: #f5f5f5;
	color: #333;
}

.drawer-body {
	padding: 12px 16px 80px;
}

.drawer-empty {
	padding: 40px 16px;
	font-size: 13px;
	color: #bbb;
	text-align: center;
}

/* ───── 面板分区标题 ───── */
.section-title {
	font-size: 12px;
	font-weight: 600;
	color: #999;
	margin: 16px 0 10px;
	padding-bottom: 6px;
	border-bottom: 1px solid #f5f5f5;
}
.section-title:first-child {
	margin-top: 0;
}

/* ───── 表单项 ───── */
.form-group {
	margin-bottom: 14px;
}

.form-group label {
	display: block;
	margin-bottom: 5px;
	font-size: 12px;
	color: #666;
}

.form-input {
	width: 100%;
	height: 32px;
	padding: 0 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	font-size: 13px;
	outline: none;
	box-sizing: border-box;
	transition: border-color 0.2s;
}
.form-input:focus {
	border-color: #40a9ff;
	box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.form-input.readonly {
	background: #f5f5f5;
	cursor: default;
	color: #999;
}

.color-row {
	display: flex;
	align-items: center;
	gap: 6px;
}

.form-color {
	width: 36px;
	height: 32px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	cursor: pointer;
	flex-shrink: 0;
	box-sizing: border-box;
}

.color-text {
	flex: 1;
	font-size: 12px;
	font-family: monospace;
}

.form-textarea {
	width: 100%;
	padding: 8px 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	font-size: 13px;
	outline: none;
	box-sizing: border-box;
	resize: vertical;
	font-family: inherit;
	line-height: 1.5;
}
.form-textarea:focus {
	border-color: #40a9ff;
	box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.form-select {
	width: 100%;
	height: 32px;
	padding: 0 10px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	font-size: 13px;
	outline: none;
	box-sizing: border-box;
	background: #fff;
	cursor: pointer;
}
.form-select:focus {
	border-color: #40a9ff;
}

.form-hint {
	padding: 12px;
	background: #fafafa;
	border-radius: 6px;
	font-size: 12px;
	color: #bbb;
	text-align: center;
}

/* ───── 抽屉底部操作按钮 ───── */
.drawer-actions {
	display: flex;
	gap: 8px;
	margin-top: 20px;
	padding-top: 16px;
	border-top: 1px solid #f0f0f0;
}

.btn-action {
	flex: 1;
	height: 34px;
	border: 1px solid #d9d9d9;
	border-radius: 6px;
	background: #fff;
	cursor: pointer;
	font-size: 13px;
	color: #333;
	transition: all 0.2s;
}
.btn-action:hover {
	border-color: #40a9ff;
	color: #1890ff;
}
.btn-action.primary {
	background: #1890ff;
	border-color: #1890ff;
	color: #fff;
}
.btn-action.primary:hover {
	background: #40a9ff;
	border-color: #40a9ff;
}

/* ───── 抽屉过渡动画 ───── */
.drawer-slide-enter-active,
.drawer-slide-leave-active {
	transition: all 0.25s ease;
}
.drawer-slide-enter-from,
.drawer-slide-leave-to {
	transform: translateX(100%);
	opacity: 0;
}

.drawer-overlay {
	position: absolute;
	inset: 0;
	background: rgba(0, 0, 0, 0.1);
	z-index: 15;
}

.hidden-input {
	display: none;
}
</style>
