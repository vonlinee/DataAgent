/*
 * Copyright 2026-2026 the original author or authors.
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
package com.alibaba.cloud.ai.dataagent.dto.planner

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

import com.alibaba.cloud.ai.dataagent.constant.Constant
import com.alibaba.cloud.ai.dataagent.util.JsonUtil
import com.fasterxml.jackson.annotation.JsonIgnore

data class Plan(
    @field:JsonPropertyDescription("简要描述你的分析思路。必须明确提到你检查了哪些表和字段")
    @field:JsonProperty("thought_process")
    var thoughtProcess: String?,


    @field:JsonProperty("execution_plan")
    @field:JsonPropertyDescription("执行计划的步骤列表")
    var executionPlan: MutableList<ExecutionStep?>?
) {

    constructor() : this(null, null)

    override fun toString(): String {
        return "Plan{thoughtProcess='$thoughtProcess', executionPlan=$executionPlan}"
    }

    companion object {
        /**
         * 为NL2SQL模式准备的Plan，只走SQL生成，并将实际问题作为步骤指令传给下游。
         */
        @JvmStatic
        fun nl2SqlPlan(instruction: String): String? {
            require(instruction.isNotBlank()) { "NL2SQL instruction must not be blank" }
            val step = ExecutionStep(
                step = 1,
                toolToUse = Constant.SQL_GENERATE_NODE,
                toolParameters = ToolParameters(instruction = instruction)
            )
            val plan = Plan("根据问题生成SQL", mutableListOf(step))
            try {
                return JsonUtil.toPrettyJsonString(plan)
            } catch (e: Throwable) {
                throw IllegalStateException("Failed to serialize NL2SQL plan", e)
            }
        }
    }
}

data class ExecutionStep(
    @field:JsonPropertyDescription("步骤顺序号")
    @field:JsonProperty("step")
    var step: Int,

    @field:JsonPropertyDescription("工具名称")
    @field:JsonProperty("tool_to_use")
    var toolToUse: String?,

    @field:JsonPropertyDescription("工具参数")
    @field:JsonProperty("tool_parameters")
    var toolParameters: ToolParameters?
) {

    constructor() : this(0, null, null)

    override fun toString(): String {
        return ("ExecutionStep{" + "step=" + step + ", toolToUse='" + toolToUse + '\'' + ", toolParameters="
                + toolParameters + '}')
    }

    @JsonIgnore
    fun getSummaryAndRecommendations(): String? {
        return toolParameters?.summaryAndRecommendations
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ToolParameters @JvmOverloads constructor(
    // 统一指令字段：
    // 1. SQL_GENERATE_NODE -> 存当前步骤要做的详细的 SQL 需求
    // 2. PYTHON_GENERATE_NODE -> 存当前步骤要做的详细的编程需求
    @field:JsonPropertyDescription("当工具名称tool_to_use是SQL_GENERATE_NODE时这里的值为 当前步骤要做的详细的 SQL 需求，是PYTHON_GENERATE_NODE时填当前步骤要做的详细的编程需求")
    @field:JsonProperty("instruction")
    var instruction: String?, // REPORT_GENERATOR_NODE专用。报告的大纲、需要回答的关键问题和建议方向。

    @field:JsonPropertyDescription("REPORT_GENERATOR_NODE节点专用,仅 REPORT 节点需要此字段，报告的大纲")
    @field:JsonProperty("summary_and_recommendations")
    var summaryAndRecommendations: String? = null,

    // --- 运行态字段 ---
    // Planner 永远不填这个字段（Prompt里根本不提它）
    // 但是 SQL_GENERATE_NODE 运行完后，会把生成的 SQL 塞进来
    @field:JsonPropertyDescription("SQL_GENERATE_NODE 运行完后，会把生成的 SQL 塞进来")
    @field:JsonProperty("sql_query")
    var sqlQuery: String? = null
) {
    constructor() : this(null, null, null)
}