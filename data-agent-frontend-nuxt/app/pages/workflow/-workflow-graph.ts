export type WorkflowGraphNode = {
	id: string;
};

export type WorkflowGraphEdge = {
	id: string;
};

export type WorkflowGraphGraph = {
	/**
	 * 所有节点
	 */
	nodes: WorkflowGraphNode[];
	/**
	 * 所有边
	 */
	edges: WorkflowGraphEdge[];
};
