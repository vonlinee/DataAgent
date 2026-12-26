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

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull


/**
 * Business knowledge management entity class
 */
class CreateBusinessKnowledgeDTO(// Business term
    @field:NotBlank(message = "Business term cannot be empty")
    var businessTerm: String?, // Description
    @field:NotBlank(message = "Description cannot be empty")
    var description: String?, // Synonyms, comma separated
    var synonyms: String?,
    var isRecall: Boolean? = false,

    /**
     * Associated agent ID
     */
    @field:NotNull(message = "Agent ID cannot be Null")
    var agentId: Long?,

    /**
     * 相关的 SQL 片段
     */
    var sqlFragment: String?
) {

    constructor() : this(null, null, null, null, null, null)

    companion object {
        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }
    }

    class Builder {
        private var description: String? = null
        private var agentId: Long? = null
        private var sqlFragment: String? = null
        private var businessTerm: String? = null
        fun description(description: String?): Builder {
            this.description = description
            return this
        }

        private var synonyms: String? = null
        fun synonyms(synonyms: String?): Builder {
            this.synonyms = synonyms
            return this
        }

        private var isRecall: Boolean? = null
        fun isRecall(isRecall: Boolean?): Builder {
            this.isRecall = isRecall
            return this
        }

        fun agentId(agentId: Long?): Builder {
            this.agentId = agentId
            return this
        }

        fun sqlFragment(sqlFragment: String?): Builder {
            this.sqlFragment = sqlFragment
            return this
        }

        fun businessTerm(businessTerm: String?): Builder {
            this.businessTerm = businessTerm
            return this
        }

        fun build(): CreateBusinessKnowledgeDTO {
            return CreateBusinessKnowledgeDTO(
                businessTerm, description, synonyms, isRecall, agentId, sqlFragment
            )
        }
    }
}

data class UpdateBusinessKnowledgeDTO(
    @field:NotBlank(message = "Business term cannot be empty")
    var businessTerm: String?,
    @field:NotBlank(message = "Description cannot be empty")
    var description: String?, // Synonyms, comma separated
    /**
     * 同义词
     */
    var synonyms: String?,
    /**
     * 相关的 SQL 片段
     */
    var sqlFragment: String?,

    /**
     * agent id
     */
    @field:NotNull(message = "Agent ID cannot be Null")
    var agentId: Long?
) {

    constructor() : this(null, null, null, null, null)

    class Builder {
        private var description: String? = null
        private var synonyms: String? = null

        private var sqlFragment: String? = null

        private var businessTerm: String? = null
        private var agentId: Long? = null
        fun description(description: String?): Builder {
            this.description = description
            return this
        }

        fun synonyms(synonyms: String?): Builder {
            this.synonyms = synonyms
            return this
        }

        fun sqlFragment(sqlFragment: String?): Builder {
            this.sqlFragment = sqlFragment
            return this
        }

        fun businessTerm(businessTerm: String?): Builder {
            this.businessTerm = businessTerm
            return this
        }

        fun agentId(agentId: Long?): Builder {
            this.agentId = agentId
            return this
        }

        fun build(): UpdateBusinessKnowledgeDTO {
            return UpdateBusinessKnowledgeDTO(
                businessTerm, description, synonyms, sqlFragment, agentId
            )
        }
    }

    companion object {
        @JvmStatic
        fun builder(): UpdateBusinessKnowledgeDTO.Builder {
            return Builder()
        }
    }
}