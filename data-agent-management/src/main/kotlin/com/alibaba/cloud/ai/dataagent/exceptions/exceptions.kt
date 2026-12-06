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
package com.alibaba.cloud.ai.dataagent.exceptions

import com.fasterxml.jackson.core.JsonProcessingException
import java.io.Serial

class InternalServerException(message: String?) : java.lang.RuntimeException(message)

class RuntimeSqlException : RuntimeException {
    constructor()

    constructor(message: String?) : super(message)

    constructor(message: String?, cause: Throwable?) : super(message, cause)

    constructor(cause: Throwable?) : super(cause)

    companion object {
        @Serial
        private const val serialVersionUID = 5224696788505678598L
    }
}

class InvalidInputException : java.lang.RuntimeException {
    private var data: Any? = null

    constructor(message: String?) : super(message)

    constructor(message: String?, data: Any?) : super(message) {
        this.data = data
    }

    fun getData(): Any? {
        return data
    }
}

/**
 * A wrapper unchecked exception for JsonProcessingException
 */
class UncheckedJsonProcessingException(message: String?, cause: JsonProcessingException?) :
    RuntimeException(message, cause) {
    constructor(cause: JsonProcessingException?) : this(cause?.message, cause)
}
