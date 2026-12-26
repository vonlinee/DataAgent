package com.alibaba.cloud.ai.dataagent.service.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.alibaba.cloud.ai.dataagent.mapper.WorkflowGraphMapper;
import com.alibaba.cloud.ai.dataagent.workflow.model.WorkflowEdgeInsert;
import com.alibaba.cloud.ai.dataagent.workflow.model.WorkflowNodeInsert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkflowGraphService {

	private final WorkflowGraphMapper workflowGraphMapper;
	private final ObjectMapper objectMapper;

	public Map<String, Object> load(Long agentId) {
		List<Map<String, Object>> nodes = workflowGraphMapper.findNodes(agentId);
		List<Map<String, Object>> edges = workflowGraphMapper.findEdges(agentId);
		return Map.of("nodes", nodes, "edges", edges);
	}

	public String loadJson(Long agentId) throws Exception {
		return objectMapper.writeValueAsString(load(agentId));
	}

	public void save(Long agentId, JsonNode graph) {
		workflowGraphMapper.deleteEdges(agentId);
		workflowGraphMapper.deleteNodes(agentId);
		int order = 0;
		for (JsonNode node : graph.path("nodes")) {
			WorkflowNodeInsert insert = new WorkflowNodeInsert();
			insert.setAgentId(agentId);
			insert.setNodeId(text(node, "id"));
			insert.setNodeType(text(node, "type", "step"));
			insert.setNodeName(text(node, "label", text(node, "id")));
			insert.setX(number(node, "x"));
			insert.setY(number(node, "y"));
			insert.setConfig(node.path("config").toString());
			insert.setSortOrder(order++);
			workflowGraphMapper.insertNode(insert);
		}
		for (JsonNode edge : graph.path("edges")) {
			WorkflowEdgeInsert insert = new WorkflowEdgeInsert();
			insert.setAgentId(agentId);
			insert.setEdgeId(text(edge, "id"));
			insert.setSource(text(edge, "source"));
			insert.setTarget(text(edge, "target"));
			insert.setEdgeType(text(edge, "type", "default"));
			insert.setCondition(text(edge, "condition"));
			workflowGraphMapper.insertEdge(insert);
		}
	}

	private String text(JsonNode node, String field) { return text(node, field, null); }
	private String text(JsonNode node, String field, String fallback) { return node.hasNonNull(field) ? node.get(field).asText() : fallback; }
	private Double number(JsonNode node, String field) { return node.hasNonNull(field) ? node.get(field).asDouble() : 0D; }
}
