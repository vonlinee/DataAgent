import {
	type Graph,
	History,
	MiniMap,
	Node,
	Scroller,
	Snapline,
} from '@antv/x6';

/**
 * 安装默认插件
 * @param graph antv/x6 graph 实例
 */
export function installDefaultPlugins(graph: Graph) {
	if (!graph) {
		return;
	}

	// Snapline 插件可以使节点在拖动过程中显示与其他节点的对齐线
	graph.use(
		new Snapline({
			enabled: true,
		}),
	);

	// Scroller 插件可以使画布支持滚动
	graph.use(
		new Scroller({
			enabled: true,
			pannable: true,
		}),
	);

	// 启用历史记录功能
	graph.use(
		new History({
			enabled: true,
		}),
	);
	// 通过插件 MiniMap 启用小地图功能
	graph.use(
		new MiniMap({
			container: document.getElementById('minimap') as HTMLElement | undefined,
		}),
	);
}

/**
 * 打印图的信息，用于调试
 * @param graph
 * @param node
 */
export function printNode(graph: Graph, node: Node) {
	console.log('=== 节点调试信息 ===');
	console.log('node:', node);
	console.log('node id:', node.id);
	console.log('node shape:', node.shape);
	console.log('node position:', node.getPosition()); // { x, y }
	console.log('node size:', node.getSize()); // { width, height }
	console.log('node attrs:', node.getAttrs());
	console.log('node visible:', node.visible);
	console.log('all nodes:', graph.getNodes().length);
}
