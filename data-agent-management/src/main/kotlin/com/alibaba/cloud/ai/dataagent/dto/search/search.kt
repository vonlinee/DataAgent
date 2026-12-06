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
package com.alibaba.cloud.ai.dataagent.dto.search

import java.io.Serial
import java.io.Serializable

import org.springframework.ai.vectorstore.SearchRequest
import org.springframework.ai.vectorstore.filter.Filter

class AgentSearchRequest : Serializable {
    var agentId: String? = null

    var docVectorType: String? = null

    var similarityThreshold: Double? = 0.2

    var query: String? = null

    var topK: Int? = null

    companion object {
        @Serial
        private const val serialVersionUID = 1L

        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }
    }

    class Builder {

        var agentId: String? = null
        var docVectorType: String? = null
        var similarityThreshold: Double? = null
        var query: String? = null
        var topK: Int? = null

        fun agentId(agentId: String?): Builder {
            this.agentId = agentId
            return this
        }

        fun query(query: String?): Builder {
            this.query = query
            return this
        }

        fun docVectorType(docVectorType: String?): Builder {
            this.docVectorType = docVectorType
            return this
        }

        fun topK(topK: Int?): Builder {
            this.topK = topK
            return this
        }

        fun similarityThreshold(similarityThreshold: Double?): Builder {
            this.similarityThreshold = similarityThreshold
            return this
        }

        fun build(): AgentSearchRequest {
            return AgentSearchRequest().apply {
                this.agentId = this@Builder.agentId
                this.docVectorType = this@Builder.docVectorType
                this.similarityThreshold = this@Builder.similarityThreshold
                this.query = this@Builder.query
                this.topK = this@Builder.topK
            }
        }
    }
}

// === 基础参数 ===
class HybridSearchRequest(
    var query: String,
    var topK: Int,
    var similarityThreshold: Double = 0.0,
    var filterExpression: Filter.Expression?,
    // 向量检索权重
    var vectorWeight: Double? = 0.5,
    // 关键词检索权重
    var keywordWeight: Double? = 0.5,
    // 是否开启重排序模型
    var isUseRerank: Boolean = false,
    // 扩展参数包将来某种数据库的特有参数
    var extraParams: MutableMap<String?, Any?>? = mutableMapOf()
) : Serializable {

    constructor() : this("", 0, 0.0, null, 0.5, 0.5, false, mutableMapOf())

    companion object {
        @Serial
        private const val serialVersionUID = 1L

        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }
    }

    fun toVectorSearchRequest(): SearchRequest {
        return SearchRequest.builder()
            .query(this.query)
            .topK(this.topK)
            .similarityThreshold(this.similarityThreshold)
            .filterExpression(this.filterExpression)
            .build()
    }

    init {
        this.similarityThreshold = similarityThreshold
        this.filterExpression = filterExpression
        this.vectorWeight = vectorWeight
        this.keywordWeight = keywordWeight
        this.isUseRerank = isUseRerank
        this.extraParams = extraParams
    }

    class Builder {
        var query: String? = ""
        var topK: Int? = 0
        var similarityThreshold: Double? = 0.0
        var filterExpression: Filter.Expression? = null
        var vectorWeight: Double? = 0.5
        var keywordWeight: Double? = 0.5
        var useRerank: Boolean? = false
        var extraParams: MutableMap<String?, Any?>? = mutableMapOf()
        fun query(query: String?): Builder {
            this.query = query ?: ""
            return this
        }

        fun topK(topK: Int?): Builder {
            this.topK = topK
            return this
        }

        fun similarityThreshold(similarityThreshold: Double?): Builder {
            this.similarityThreshold = similarityThreshold
            return this
        }

        fun filterExpression(filterExpression: Filter.Expression?): Builder {
            this.filterExpression = filterExpression
            return this
        }

        fun vectorWeight(vectorWeight: Double?): Builder {
            this.vectorWeight = vectorWeight
            return this
        }

        fun keywordWeight(keywordWeight: Double?): Builder {
            this.keywordWeight = keywordWeight
            return this
        }

        fun useRerank(useRerank: Boolean?): Builder {
            this.useRerank = useRerank
            return this
        }

        fun extraParams(extraParams: MutableMap<String?, Any?>?): Builder {
            this.extraParams = extraParams
            return this
        }

        fun build(): HybridSearchRequest {
            return HybridSearchRequest(
                query = query!!,
                topK = topK!!,
                similarityThreshold = similarityThreshold!!,
                filterExpression = filterExpression,
                vectorWeight = vectorWeight,
                keywordWeight = keywordWeight,
                isUseRerank = useRerank!!,
                extraParams = extraParams
            )
        }
    }
}
