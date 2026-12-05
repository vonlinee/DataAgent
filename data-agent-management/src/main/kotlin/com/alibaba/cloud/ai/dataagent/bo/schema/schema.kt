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
package com.alibaba.cloud.ai.dataagent.bo.schema

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

data class SchemaInfoBO(
    var name: String? = null,
    var description: String? = null
) {
    constructor() : this(null, null)
}

data class DatabaseInfoBO(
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

        fun name(name: String?): Builder {
            this.name = name
            return this
        }

        fun description(description: String?): Builder {
            this.description = description
            return this
        }

        fun build(): DatabaseInfoBO = DatabaseInfoBO(name, description)
    }
}

data class DisplayStyleBO(
    /** 图表类型，如：table, bar, line, pie等 */
    @field:JsonProperty(required = true)
    @field:JsonPropertyDescription("图表类型，取值范围：table、 bar、 line、 pie等")
    var type: String? = null,
    /** 图表标题 */
    @field:JsonProperty(required = true)
    @field:JsonPropertyDescription("图表标题")
    var title: String? = null,
    /** X轴字段名 */
    @field:JsonProperty(required = false)
    @field:JsonPropertyDescription("X轴字段名")
    var x: String? = null,
    /** Y轴字段名列表 */
    @field:JsonProperty(required = false)
    @field:JsonPropertyDescription("Y轴字段名列表")
    var y: List<String>? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var type: String? = null
        private var title: String? = null
        private var x: String? = null
        private var y: List<String>? = null

        fun type(type: String?): Builder {
            this.type = type
            return this
        }

        fun title(title: String?): Builder {
            this.title = title
            return this
        }

        fun x(x: String?): Builder {
            this.x = x
            return this
        }

        fun y(y: List<String>?): Builder {
            this.y = y
            return this
        }

        fun build(): DisplayStyleBO = DisplayStyleBO(type, title, x, y)
    }
}

data class ForeignKeyInfoBO(
    var table: String? = null,
    var column: String? = null,
    var referencedTable: String? = null,
    var referencedColumn: String? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var table: String? = null
        private var column: String? = null
        private var referencedTable: String? = null
        private var referencedColumn: String? = null

        fun table(table: String?): Builder {
            this.table = table
            return this
        }

        fun column(column: String?): Builder {
            this.column = column
            return this
        }

        fun referencedTable(referencedTable: String?): Builder {
            this.referencedTable = referencedTable
            return this
        }

        fun referencedColumn(referencedColumn: String?): Builder {
            this.referencedColumn = referencedColumn
            return this
        }

        fun build(): ForeignKeyInfoBO = ForeignKeyInfoBO(table, column, referencedTable, referencedColumn)
    }
}

data class ResultBO(
    var resultSet: ResultSetBO? = null,
    var displayStyle: DisplayStyleBO? = null
) {
    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        private var resultSet: ResultSetBO? = null
        private var displayStyle: DisplayStyleBO? = null

        fun resultSet(resultSet: ResultSetBO?): Builder {
            this.resultSet = resultSet
            return this
        }

        fun displayStyle(displayStyle: DisplayStyleBO?): Builder {
            this.displayStyle = displayStyle
            return this
        }

        fun build(): ResultBO = ResultBO(resultSet, displayStyle)
    }
}

data class TableInfoBO(
    /**
     * 数据源ID
     */
    var dataSourceId: Int?,
    var schema: String?,
    var name: String?,
    var description: String?,
    var type: String?,
    var foreignKey: String?,
    var primaryKeys: MutableList<String?>?,
    var columns: MutableList<ColumnInfoBO?>?
) {

    class Builder {
        var dataSourceId: Int? = null
        var schema: String? = null
        var name: String? = null
        var description: String? = null
        var type: String? = null
        var foreignKey: String? = null
        var primaryKeys: MutableList<String?>? = null
        var columns: MutableList<ColumnInfoBO?>? = null
        fun dataSourceId(dataSourceId: Int?): Builder {
            this.dataSourceId = dataSourceId
            return this
        }

        fun schema(schema: String?): Builder {
            this.schema = schema
            return this
        }

        fun name(name: String?): Builder {
            this.name = name
            return this
        }

        fun description(description: String?): Builder {
            this.description = description
            return this
        }

        fun type(type: String?): Builder {
            this.type = type
            return this
        }

        fun foreignKey(foreignKey: String?): Builder {
            this.foreignKey = foreignKey
            return this
        }

        fun primaryKeys(primaryKeys: MutableList<String?>?): Builder {
            this.primaryKeys = primaryKeys
            return this
        }

        fun columns(columns: MutableList<ColumnInfoBO?>?): Builder {
            this.columns = columns
            return this
        }

        fun build(): TableInfoBO {
            return TableInfoBO(dataSourceId, schema, name, description, type, foreignKey, primaryKeys, columns)
        }
    }

    constructor() : this(null, null, null, null, null, null, null, null)

    companion object {

        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }

        @JvmStatic
        fun of(tableName: String?): TableInfoBO {
            return TableInfoBO(null, null, tableName, null, null, null, null, null)
        }
    }
}

data class ColumnInfoBO(
    var name: String?,
    /**
     * the schema name.
     */
    var schemaName: String?,
    var tableName: String?,
    var description: String?,
    var type: String?,
    var primary: Boolean,
    var notnull: Boolean,
    var samples: String?
) {
    constructor() : this(null, null, null, null, null, false, false, null)

    fun getQualifiedTableName(): String {
        var result = ""
        if (this.schemaName != null) {
            result += this.schemaName + "."
        }
        return result + this.tableName
    }

    fun getQualifiedColumnName(): String {
        return this.getQualifiedTableName() + "." + this.name
    }

    fun isPrimary(): Boolean {
        return this.primary
    }

    fun isNotnull(): Boolean {
        return this.notnull
    }

    class Builder {
        var name: String? = null
        var schemaName: String? = null
        var tableName: String? = null
        var description: String? = null
        var type: String? = null
        var primary: Boolean = false
        var notnull: Boolean = false
        var samples: String? = null
        fun name(name: String?): Builder {
            this.name = name
            return this
        }

        fun schemaName(schemaName: String?): Builder {
            this.schemaName = schemaName
            return this
        }

        fun tableName(tableName: String?): Builder {
            this.tableName = tableName
            return this
        }

        fun description(description: String?): Builder {
            this.description = description
            return this
        }

        fun type(type: String?): Builder {
            this.type = type
            return this
        }

        fun primary(primary: Boolean): Builder {
            this.primary = primary
            return this
        }

        fun notnull(notnull: Boolean): Builder {
            this.notnull = notnull
            return this
        }

        fun samples(samples: String?): Builder {
            this.samples = samples
            return this
        }

        fun build(): ColumnInfoBO {
            return ColumnInfoBO(name, schemaName, tableName, description, type, primary, notnull, samples)
        }
    }

    companion object {
        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }
    }
}

data class ResultSetBO(
    var column: MutableList<String?>?,
    var data: MutableList<MutableMap<String?, String?>?>?,
    var errorMsg: String?
) : Cloneable {

    constructor() : this(null, null, null)

    public override fun clone(): ResultSetBO {
        return ResultSetBO(
            this.column?.toMutableList(),
            this.data?.map {
                it?.toMutableMap()
            }?.toMutableList(),
            this.errorMsg
        )
    }

    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {

        var column: MutableList<String?>? = null
        var data: MutableList<MutableMap<String?, String?>?>? = null
        var errorMsg: String? = null
        fun column(column: MutableList<String?>?): Builder {
            this.column = column
            return this
        }

        fun data(data: MutableList<MutableMap<String?, String?>?>?): Builder {
            this.data = data
            return this
        }

        fun errorMsg(errorMsg: String?): Builder {
            this.errorMsg = errorMsg
            return this
        }

        fun build(): ResultSetBO {
            return ResultSetBO(column, data, errorMsg)
        }
    }
}
