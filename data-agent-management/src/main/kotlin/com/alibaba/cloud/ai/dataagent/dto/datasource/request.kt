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
package com.alibaba.cloud.ai.dataagent.dto.datasource

import com.alibaba.cloud.ai.dataagent.bo.DbConfigBO
import java.io.Serializable
import java.util.Objects

data class SchemaInitRequest(
    var dbConfig: DbConfigBO? = null,
    var tables: MutableList<String?>? = null
) : Serializable {
    override fun toString(): String {
        return "SchemaInitRequest{dbConfig=$dbConfig, tables=$tables}"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        val that = other as SchemaInitRequest
        return dbConfig == that.dbConfig && tables == that.tables
    }

    override fun hashCode(): Int {
        return Objects.hash(dbConfig, tables)
    }
}

/** Optional filters for querying initialized datasource column metadata.  */
data class DatasourceTableColumnQuery(
    /** Exact match for one datasource ID.  */
    var datasourceId: Int?,
    /** Exact match for any datasource ID in this list.  */
    var datasourceIds: MutableList<Int?>?,
    /** Exact match for one schema name.  */
    var schemaName: String?,
    /** Exact match for any schema name in this list.  */
    var schemaNames: MutableList<String?>?,
    /** Exact match for one table name.  */
    var tableName: String?,
    /** Exact match for any table name in this list.  */
    var tableNames: MutableList<String?>?,
    /** Fuzzy match for one table name fragment.  */
    var tableNameLike: String?,
    /** Fuzzy match for any table name fragment in this list.  */
    var tableNameLikes: MutableList<String?>?,
    /** Exact match for any qualified table name fragment in this list. like 'sakila.fiml'  */
    var qualifiedTableNames: MutableList<String?>?,
    /** Exact match for one column name.  */
    var columnName: String?,
    /** Exact match for any column name in this list.  */
    var columnNames: MutableList<String?>?,
    /** Fuzzy match for one column name fragment.  */
    var columnNameLike: String?,
    /** Fuzzy match for any column name fragment in this list.  */
    var columnNameLikes: MutableList<String?>?,
    /** Fuzzy match across column name, type, and comment.  */
    var keyword: String?,
    /** Exact match for the stored column data type.  */
    var dataType: String?,
    /** Restrict results to primary-key columns when true.  */
    var primaryOnly: Boolean?,
    /** Restrict results to non-null columns when true.  */
    var notNullOnly: Boolean?,
    /** Restrict results to columns without either supported constraint.  */
    var noConstraint: Boolean?,
    /** Zero-based offset for a paged metadata query.  */
    var offset: Int?,
    /** Maximum number of rows for a paged metadata query.  */
    var limit: Int?
) {

    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        var datasourceId: Int? = null
        var datasourceIds: MutableList<Int?>? = null
        var schemaName: String? = null
        var schemaNames: MutableList<String?>? = null
        var tableName: String? = null
        var tableNames: MutableList<String?>? = null
        var tableNameLike: String? = null
        var tableNameLikes: MutableList<String?>? = null
        var qualifiedTableNames: MutableList<String?>? = null
        var columnName: String? = null
        var columnNames: MutableList<String?>? = null
        var columnNameLike: String? = null
        var columnNameLikes: MutableList<String?>? = null
        var keyword: String? = null
        var dataType: String? = null
        var primaryOnly: Boolean? = null
        var notNullOnly: Boolean? = null
        var noConstraint: Boolean? = null
        var offset: Int? = null
        var limit: Int? = null

        fun datasourceId(datasourceId: Int?): Builder {
            this.datasourceId = datasourceId
            return this
        }

        fun datasourceIds(datasourceIds: MutableList<Int?>?): Builder {
            this.datasourceIds = datasourceIds
            return this
        }

        fun schemaName(schemaName: String?): Builder {
            this.schemaName = schemaName
            return this
        }

        fun schemaNames(schemaNames: MutableList<String?>?): Builder {
            this.schemaNames = schemaNames
            return this
        }

        fun tableName(tableName: String?): Builder {
            this.tableName = tableName
            return this
        }

        fun tableNames(tableNames: MutableList<String?>?): Builder {
            this.tableNames = tableNames
            return this
        }

        fun tableNameLike(tableNameLike: String?): Builder {
            this.tableNameLike = tableNameLike
            return this
        }

        fun tableNameLikes(tableNameLikes: MutableList<String?>?): Builder {
            this.tableNameLikes = tableNameLikes
            return this
        }

        fun qualifiedTableNames(qualifiedTableNames: MutableList<String?>?): Builder {
            this.qualifiedTableNames = qualifiedTableNames
            return this
        }

        fun columnName(columnName: String?): Builder {
            this.columnName = columnName
            return this
        }

        fun columnNames(columnNames: MutableList<String?>?): Builder {
            this.columnNames = columnNames
            return this
        }

        fun columnNameLike(columnNameLike: String?): Builder {
            this.columnNameLike = columnNameLike
            return this
        }

        fun columnNameLikes(columnNameLikes: MutableList<String?>?): Builder {
            this.columnNameLikes = columnNameLikes
            return this
        }

        fun keyword(keyword: String?): Builder {
            this.keyword = keyword
            return this
        }

        fun dataType(dataType: String?): Builder {
            this.dataType = dataType
            return this
        }

        fun primaryOnly(primaryOnly: Boolean?): Builder {
            this.primaryOnly = primaryOnly
            return this
        }

        fun notNullOnly(notNullOnly: Boolean?): Builder {
            this.notNullOnly = notNullOnly
            return this
        }

        fun noConstraint(noConstraint: Boolean?): Builder {
            this.noConstraint = noConstraint
            return this
        }

        fun offset(offset: Int?): Builder {
            this.offset = offset
            return this
        }

        fun limit(limit: Int?): Builder {
            this.limit = limit
            return this
        }

        fun build(): DatasourceTableColumnQuery {
            return DatasourceTableColumnQuery(
                datasourceId,
                datasourceIds,
                schemaName,
                schemaNames,
                tableName,
                tableNames,
                tableNameLike,
                tableNameLikes,
                qualifiedTableNames,
                columnName,
                columnNames,
                columnNameLike,
                columnNameLikes,
                keyword,
                dataType,
                primaryOnly,
                notNullOnly,
                noConstraint,
                offset,
                limit
            )
        }
    }
}