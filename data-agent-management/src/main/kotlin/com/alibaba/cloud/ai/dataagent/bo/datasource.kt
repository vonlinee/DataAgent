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
package com.alibaba.cloud.ai.dataagent.bo

data class DbConfigBO(
    var schema: String?,
    var url: String?,
    var username: String?,
    var connectionType: String?,
    var password: String?,
    var dialectType: String?
) {

    constructor() : this(null, null, null, null, null, null)

    override fun toString(): String {
        return """
            DbConfigBO(schema=$schema, url=$url, username=$username, connectionType=$connectionType, dialectType=$dialectType)
        """.trimIndent()
    }

    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()
    }

    class Builder {
        var schema: String? = null
        var url: String? = null
        var username: String? = null
        var connectionType: String? = null
        var password: String? = null
        var dialectType: String? = null
        fun schema(schema: String?): Builder {
            this.schema = schema
            return this
        }

        fun url(url: String?): Builder {
            this.url = url
            return this
        }

        fun username(username: String?): Builder {
            this.username = username
            return this
        }

        fun connectionType(connectionType: String?): Builder {
            this.connectionType = connectionType
            return this
        }

        fun password(password: String?): Builder {
            this.password = password
            return this
        }

        fun dialectType(dialectType: String?): Builder {
            this.dialectType = dialectType
            return this
        }

        fun build(): DbConfigBO {
            return DbConfigBO(
                schema, url, username, connectionType, password, dialectType
            )
        }
    }
}
