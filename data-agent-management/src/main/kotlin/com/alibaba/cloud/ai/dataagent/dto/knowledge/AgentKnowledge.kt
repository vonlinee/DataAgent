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
package com.alibaba.cloud.ai.dataagent.dto.knowledge

import com.alibaba.cloud.ai.dataagent.annotation.InEnum
import com.alibaba.cloud.ai.dataagent.enums.EmbeddingStatus
import com.alibaba.cloud.ai.dataagent.enums.KnowledgeType
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile

data class UpdateKnowledgeDTO(
    /**
     * 知识ID
     */
    @field:NotNull(message = "知识ID不能为空")
    private val knowledgeId: Int? = null,
    /**
     * 知识标题
     */
    @field:NotBlank(message = "知识标题不能为空")
    var title: String? = null,

    // 不更新question，只更新title和content。question要更新直接创建新的知识
    /**
     * 内容（当type=QA, FAQ时必填）
     */
    @field:NotBlank(message = "内容不能为空")
    var content: String? = null
)

/**
 * 创建知识DTO
 */
data class CreateKnowledgeDTO(
    /**
     * 智能体ID
     */
    @field:NotNull(message = "智能体ID不能为空")
    var agentId: Int? = null,

    /**
     * 知识标题
     */
    @field:NotBlank(message = "知识标题不能为空")
    var title: String? = null,

    /**
     * 知识类型：DOCUMENT, QA, FAQ
     */
    @field:NotBlank(message = "知识类型不能为空")
    @field:InEnum(value = KnowledgeType::class, message = "type只能是DOCUMENT/QA/FAQ 之一")
    var type: String? = null,

    /**
     * 问题（FAQ和QA类型时必填）
     */
    var question: String? = null,

    /**
     * 内容（当type=QA, FAQ时必填）
     */
    var content: String? = null,

    /**
     * 上传的文件（当type=DOCUMENT时必填）
     */
    var file: MultipartFile? = null,

    /**
     * 分块策略类型：token, recursive 默认值是 token
     */
    var splitterType: String? = null
)

data class AgentKnowledgeQueryDTO(
    /**
     * 智能体ID（必填）
     */
    @field:NotNull(message = "agentId不能为空")
    var agentId: Int?,
    /**
     * 知识标题（模糊查询）
     */
    var title: String?,
    /**
     * 知识类型：document-文档，qa-问答，faq-常见问题
     */
    @field:InEnum(value = KnowledgeType::class, message = "type只能是DOCUMENT/QA/FAQ 之一")
    var type: String?,
    /**
     * 向量化状态：pending-待处理，processing-处理中，completed-已完成，failed-失败
     */
    @field:InEnum(
        value = EmbeddingStatus::class,
        message = "embeddingStatus只能是PENDING/PROCESSING/COMPLETED/FAILED之一"
    ) var embeddingStatus: String?,

    /**
     * 当前页码（默认第1页）
     */
    @field:NotNull(message = "pageNum不能为空")
    @field:Min(value = 1, message = "pageNum不能小于1")
    var pageNum: Int? = 1,

    /**
     * 每页大小（默认10条）
     */
    @field:NotNull(message = "pageSize不能为空")
    @field:Min(value = 1, message = "pageSize不能小于1")
    var pageSize: Int? = 10
) {
    constructor() : this(null, null, null, null, 1, 10)
}
