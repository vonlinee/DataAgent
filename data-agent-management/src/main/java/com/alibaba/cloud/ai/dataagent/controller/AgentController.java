/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.entity.Agent;
import com.alibaba.cloud.ai.dataagent.enums.AgentStatus;
import com.alibaba.cloud.ai.dataagent.service.agent.AgentService;
import com.alibaba.cloud.ai.dataagent.vo.ApiKeyResponse;
import com.alibaba.cloud.ai.dataagent.vo.ApiResponse;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Agent Management Controller
 */
@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * Get agent list
     */
    @GetMapping("/list")
    public List<Agent> list(@RequestParam(value = "status", required = false) String status,
                            @RequestParam(value = "keyword", required = false) String keyword) {
        List<Agent> result;
        if (StringUtils.isNotBlank(keyword)) {
            result = agentService.search(keyword);
        } else if (StringUtils.isNotBlank(status)) {
            result = agentService.findByStatus(status);
        } else {
            result = agentService.findAll();
        }
        return result;
    }

    /**
     * Get agent details by ID
     */
    @GetMapping("/{id}")
    public Agent get(@PathVariable Long id) {
        return checkAgentExists(id);
    }

    /**
     * Create agent
     */
    @PostMapping
    public Agent create(@RequestBody Agent agent) {
        // Set default status
        if (StringUtils.isBlank(agent.getStatus())) {
            agent.setStatus(AgentStatus.DRAFT.getStatus());
        }
        return agentService.save(agent);
    }

    /**
     * Update agent
     */
    @PutMapping("/{id}")
    public Agent update(@PathVariable Long id, @RequestBody Agent agent) {
        checkAgentExists(id);
        agent.setId(id);
        return agentService.save(agent);
    }

    @GetMapping("/{id}/workflow")
    public String getWorkflow(@PathVariable Long id) {
        String workflowDefinition = checkAgentExists(id).getWorkflowDefinition();
        if (StringUtils.isNotBlank(workflowDefinition)) {
            return workflowDefinition;
        }
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource("workflow/default-workflow.json").getInputStream(), StandardCharsets.UTF_8)) {
            return FileCopyUtils.copyToString(reader);
        }
        catch (IOException e) {
            throw new IllegalStateException("Failed to load default workflow definition", e);
        }
    }

    @PutMapping("/{id}/workflow")
    public Agent saveWorkflow(@PathVariable Long id, @RequestBody String workflowDefinition) {
        Agent agent = checkAgentExists(id);
        agent.setWorkflowDefinition(workflowDefinition);
        return agentService.save(agent);
    }

    /**
     * Delete agent
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        checkAgentExists(id);
        agentService.deleteById(id);
    }

    /**
     * Publish agent
     */
    @PostMapping("/{id}/publish")
    public Agent publish(@PathVariable Long id) {
        Agent agent = checkAgentExists(id);
        agent.setStatus(AgentStatus.PUBLISHED.getStatus());
        return agentService.save(agent);
    }

    /**
     * Offline agent
     */
    @PostMapping("/{id}/offline")
    public Agent offline(@PathVariable Long id) {
        Agent agent = checkAgentExists(id);
        agent.setStatus(AgentStatus.OFFLINE.getStatus());
        return agentService.save(agent);
    }

    /**
     * Get masked API Key status
     */
    @GetMapping("/{id}/api-key")
    public ApiResponse<ApiKeyResponse> getApiKey(@PathVariable Long id) {
        Agent agent = checkAgentExists(id);
        String masked = agentService.getApiKeyMasked(id);
        return buildApiKeyResponse(masked, agent.getApiKeyEnabled(), "获取 API Key 成功");
    }

    /**
     * Generate API Key
     */
    @PostMapping("/{id}/api-key/generate")
    public ApiResponse<ApiKeyResponse> generateApiKey(@PathVariable Long id) {
        checkAgentExists(id);
        Agent agent = agentService.generateApiKey(id);
        return buildApiKeyResponse(agent.getApiKey(), agent.getApiKeyEnabled(), "生成 API Key 成功");
    }

    /**
     * Reset API Key
     */
    @PostMapping("/{id}/api-key/reset")
    public ApiResponse<ApiKeyResponse> resetApiKey(@PathVariable Long id) {
        checkAgentExists(id);
        Agent agent = agentService.resetApiKey(id);
        return buildApiKeyResponse(agent.getApiKey(), agent.getApiKeyEnabled(), "重置 API Key 成功");
    }

    /**
     * Delete API Key
     */
    @DeleteMapping("/{id}/api-key")
    public ApiResponse<ApiKeyResponse> deleteApiKey(@PathVariable Long id) {
        checkAgentExists(id);
        Agent agent = agentService.deleteApiKey(id);
        return buildApiKeyResponse(agent.getApiKey(), agent.getApiKeyEnabled(), "删除 API Key 成功");
    }

    /**
     * Toggle API Key enable flag
     */
    @PostMapping("/{id}/api-key/enable")
    public ApiResponse<ApiKeyResponse> toggleApiKey(@PathVariable Long id, @RequestParam("enabled") boolean enabled) {
        checkAgentExists(id);
        Agent agent = agentService.toggleApiKey(id, enabled);
        return buildApiKeyResponse(agent.getApiKey() == null ? null : "****", agent.getApiKeyEnabled(),
                "更新 API Key 状态成功");
    }

    private Agent checkAgentExists(Long id) {
        Agent agent = agentService.findById(id);
        if (agent == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "agent with id: %d not found".formatted(id));
        }
        return agent;
    }

    private ApiResponse<ApiKeyResponse> buildApiKeyResponse(String apiKey, Integer apiKeyEnabled, String message) {
        return ApiResponse.success(message, new ApiKeyResponse(apiKey, apiKeyEnabled));
    }

}
