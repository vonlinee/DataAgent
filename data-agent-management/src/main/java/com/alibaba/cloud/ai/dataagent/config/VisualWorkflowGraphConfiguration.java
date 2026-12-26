/*
 * Copyright 2026 the original author or authors.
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
package com.alibaba.cloud.ai.dataagent.config;

import com.alibaba.cloud.ai.dataagent.properties.CodeExecutorProperties;
import com.alibaba.cloud.ai.dataagent.properties.WorkflowGraphProperties;
import com.alibaba.cloud.ai.dataagent.util.NodeBeanUtil;
import com.alibaba.cloud.ai.dataagent.workflow.visual.VisualWorkflowRoutes;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 工作流图可视化配置装配类。
 *
 * 不修改任何既有配置：默认情况下（未配置
 * {@code spring.ai.alibaba.data-agent.workflow-graph.file}）直接返回原
 * {@code nl2sqlGraph} Bean；配置了路由文件时，基于原工作流图的节点与分发器，
 * 按文件中的路由表重建工作流图，校验失败则启动报错实现快速失败。
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(WorkflowGraphProperties.class)
public class VisualWorkflowGraphConfiguration {

	private static final TypeReference<Map<String, Map<String, String>>> ROUTES_TYPE = new TypeReference<>() {
	};

	/**
	 * 以可视化路由配置为准的工作流图 Bean。
	 *
	 * 标记 {@code @Primary} 后，工作流图的所有消费方（GraphService 编译、
	 * checkpoint saver 序列化）统一注入该 Bean；未启用可视化配置时与原
	 * Bean 为同一实例，行为保持不变。
	 * @param nl2sqlGraph 代码编排的默认工作流图
	 * @param nodeBeanUtil 节点 Bean 工具
	 * @param codeExecutorProperties 代码执行器配置
	 * @param workflowGraphProperties 工作流图可视化配置属性
	 * @return 可视化路由配置生效后的工作流图
	 * @throws GraphStateException 路由配置非法或图构建失败时抛出
	 */
	@Bean
	@Primary
	public StateGraph visualConfiguredNl2sqlGraph(StateGraph nl2sqlGraph, NodeBeanUtil nodeBeanUtil,
			CodeExecutorProperties codeExecutorProperties, WorkflowGraphProperties workflowGraphProperties)
			throws GraphStateException {
		String routesFile = workflowGraphProperties.getFile();
		if (!StringUtils.hasText(routesFile)) {
			return nl2sqlGraph;
		}
		Map<String, Map<String, String>> routes = readRoutes(routesFile);
		log.info("Rebuilding workflow graph from visual configuration file: {}", routesFile);
		StateGraph configuredGraph = VisualWorkflowRoutes.build(routes, nl2sqlGraph, nodeBeanUtil,
				codeExecutorProperties);
		log.info("Workflow graph rebuilt from visual configuration, routes: {} sources", routes.size());
		return configuredGraph;
	}

	private Map<String, Map<String, String>> readRoutes(String routesFile) throws GraphStateException {
		Path path = Path.of(routesFile);
		if (!Files.isReadable(path)) {
			throw new GraphStateException("Workflow graph routes file not readable: " + routesFile);
		}
		try {
			Map<String, Map<String, String>> routes = new ObjectMapper()
				.readValue(Files.readString(path), ROUTES_TYPE);
			if (routes == null || routes.isEmpty()) {
				throw new GraphStateException("Workflow graph routes file is empty: " + routesFile);
			}
			return routes;
		}
		catch (IOException ex) {
			log.error("Failed to parse workflow graph routes file: {}", routesFile, ex);
			throw new GraphStateException("Failed to parse workflow graph routes file: " + routesFile);
		}
	}

}
