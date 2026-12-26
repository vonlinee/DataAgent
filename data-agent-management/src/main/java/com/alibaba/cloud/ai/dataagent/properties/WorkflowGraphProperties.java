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
package com.alibaba.cloud.ai.dataagent.properties;

import com.alibaba.cloud.ai.dataagent.constant.Constant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 工作流图可视化配置相关属性。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = WorkflowGraphProperties.CONFIG_PREFIX)
public class WorkflowGraphProperties {

	/**
	 * 配置前缀：spring.ai.alibaba.data-agent.workflow-graph
	 */
	public static final String CONFIG_PREFIX = Constant.PROJECT_PROPERTIES_PREFIX + ".workflow-graph";

	/**
	 * 可视化工作流图路由配置文件（JSON）的路径。
	 * <p>
	 * 为空时使用代码中编排的默认工作流图（行为与历史版本完全一致）； 指定文件后，服务启动时校验并按文件中的
	 * 路由表重建工作流图，校验失败将终止启动。
	 */
	private String file = "";

}
