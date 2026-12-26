package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.service.workflow.WorkflowGraphService;
import com.alibaba.cloud.ai.dataagent.workflow.visual.VisualWorkflowRoutes;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/workflow-graph")
public class WorkflowGraphController {

    private final WorkflowGraphService service;

    public WorkflowGraphController(WorkflowGraphService service) {
        this.service = service;
    }

    @GetMapping("/{agentId}")
    public Map<String, Object> get(@PathVariable Long agentId) {
        return service.load(agentId);
    }

    @GetMapping("/template")
    public Map<String, Map<String, String>> template() {
        return VisualWorkflowRoutes.defaults();
    }

    @GetMapping("/default")
    public Map<String, Object> defaultGraph() {
        return VisualWorkflowRoutes.defaultGraph();
    }

    @GetMapping("/nodes")
    public java.util.List<Map<String, String>> nodeTypes() {
        return VisualWorkflowRoutes.nodeTypes();
    }

    @GetMapping(value = "/{agentId}/json", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getJson(@PathVariable Long agentId) throws Exception {
        return service.loadJson(agentId);
    }

    @PutMapping("/{agentId}")
    public void save(@PathVariable Long agentId, @RequestBody JsonNode graph) {
        service.save(agentId, graph);
    }
}
