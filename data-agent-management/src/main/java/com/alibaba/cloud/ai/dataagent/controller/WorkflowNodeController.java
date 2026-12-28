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
package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.workflow.WorkflowNodeCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Exposes the workflow node catalog to visual editors. */
@RestController
@RequestMapping("/api/workflow-nodes")
public class WorkflowNodeController {

	/** Returns the workflow node catalog used by visual editors. */
	@GetMapping
	public List<WorkflowNodeResponse> list() {
		return WorkflowNodeCatalog.nodes()
			.stream()
			.map(node -> new WorkflowNodeResponse(node.type(), node.label(), ""))
			.toList();
	}

	/** Public node metadata returned to workflow editors. */
	public record WorkflowNodeResponse(String type, String label, String description) {
	}

}
