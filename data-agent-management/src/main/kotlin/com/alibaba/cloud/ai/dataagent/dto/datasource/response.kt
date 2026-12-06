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
package com.alibaba.cloud.ai.dataagent.dto.datasource

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.jvm.JvmName

/** Data source type returned by the data source API. */
data class DatasourceTypeDTO @JvmOverloads constructor(
    var code: Int? = null,
    var typeName: String? = null,
    var dialect: String? = null,
    var protocol: String? = null,
    var displayName: String? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var code: Int? = null
        private var typeName: String? = null
        private var dialect: String? = null
        private var protocol: String? = null
        private var displayName: String? = null

        fun code(value: Int?): Builder = apply { code = value }
        fun typeName(value: String?): Builder = apply { typeName = value }
        fun dialect(value: String?): Builder = apply { dialect = value }
        fun protocol(value: String?): Builder = apply { protocol = value }
        fun displayName(value: String?): Builder = apply { displayName = value }

        fun build(): DatasourceTypeDTO = DatasourceTypeDTO(code, typeName, dialect, protocol, displayName)
    }
}

/** Request body used to enable or disable an agent data source. */
data class ToggleDatasourceDTO @JvmOverloads constructor(
    var datasourceId: Int? = null,
    @get:JvmName("getIsActive")
    @set:JvmName("setIsActive")
    var isActive: Boolean? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var datasourceId: Int? = null
        private var isActive: Boolean? = null

        fun datasourceId(value: Int?): Builder = apply { datasourceId = value }
        fun isActive(value: Boolean?): Builder = apply { isActive = value }

        fun build(): ToggleDatasourceDTO = ToggleDatasourceDTO(datasourceId, isActive)
    }
}

/** Request body used to select tables for an agent data source. */
data class UpdateDatasourceTablesDTO @JvmOverloads constructor(
    @field:NotNull(message = "datasourceId cannot be null")
    var datasourceId: Int? = null,
    var tables: MutableList<String>? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var datasourceId: Int? = null
        private var tables: MutableList<String>? = null

        fun datasourceId(value: Int?): Builder = apply { datasourceId = value }
        fun tables(value: MutableList<String>?): Builder = apply { tables = value }

        fun build(): UpdateDatasourceTablesDTO = UpdateDatasourceTablesDTO(datasourceId, tables)
    }
}

/** Batch table and column comment changes submitted by the table browser. */
data class UpdateDatasourceCommentsDTO @JvmOverloads constructor(
    @field:NotNull(message = "tables cannot be null")
    @field:Valid
    var tables: MutableList<TableCommentDTO>? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var tables: MutableList<TableCommentDTO>? = null

        fun tables(value: MutableList<TableCommentDTO>?): Builder = apply { tables = value }

        fun build(): UpdateDatasourceCommentsDTO = UpdateDatasourceCommentsDTO(tables)
    }

    data class TableCommentDTO @JvmOverloads constructor(
        var schema: String? = null,
        @field:NotNull(message = "table name cannot be null")
        var name: String? = null,
        var description: String? = null,
        @field:Valid
        var columns: MutableList<ColumnCommentDTO>? = null
    ) {
        companion object {
            @JvmStatic
            fun builder(): Builder = Builder()
        }

        class Builder {
            private var schema: String? = null
            private var name: String? = null
            private var description: String? = null
            private var columns: MutableList<ColumnCommentDTO>? = null

            fun schema(value: String?): Builder = apply { schema = value }
            fun name(value: String?): Builder = apply { name = value }
            fun description(value: String?): Builder = apply { description = value }
            fun columns(value: MutableList<ColumnCommentDTO>?): Builder = apply { columns = value }

            fun build(): TableCommentDTO = TableCommentDTO(schema, name, description, columns)
        }
    }

    data class ColumnCommentDTO @JvmOverloads constructor(
        @field:NotNull(message = "column name cannot be null")
        var name: String? = null,
        var description: String? = null
    ) {
        companion object {
            @JvmStatic
            fun builder(): Builder = Builder()
        }

        class Builder {
            private var name: String? = null
            private var description: String? = null

            fun name(value: String?): Builder = apply { name = value }
            fun description(value: String?): Builder = apply { description = value }

            fun build(): ColumnCommentDTO = ColumnCommentDTO(name, description)
        }
    }
}

/** Describes why SQL generation should be retried. */
data class SqlRetryDto(
    val reason: String,
    val semanticFail: Boolean,
    val sqlExecuteFail: Boolean
) {
    fun reason(): String = reason

    fun semanticFail(): Boolean = semanticFail

    fun sqlExecuteFail(): Boolean = sqlExecuteFail

    companion object {
        @JvmStatic
        fun semantic(reason: String): SqlRetryDto = SqlRetryDto(reason, true, false)

        @JvmStatic
        fun sqlExecute(reason: String): SqlRetryDto = SqlRetryDto(reason, false, true)

        @JvmStatic
        fun empty(): SqlRetryDto = SqlRetryDto("", false, false)

        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var reason: String = ""
        private var semanticFail: Boolean = false
        private var sqlExecuteFail: Boolean = false

        fun reason(value: String): Builder = apply { reason = value }
        fun semanticFail(value: Boolean): Builder = apply { semanticFail = value }
        fun sqlExecuteFail(value: Boolean): Builder = apply { sqlExecuteFail = value }

        fun build(): SqlRetryDto = SqlRetryDto(reason, semanticFail, sqlExecuteFail)
    }
}
