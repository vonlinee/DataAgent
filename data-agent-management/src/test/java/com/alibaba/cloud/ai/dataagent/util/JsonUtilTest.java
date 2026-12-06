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
package com.alibaba.cloud.ai.dataagent.util;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilTest {

    @Test
    void testGetObjectMapper_parsesJson() {
        JsonNode node = JsonUtil.readJsonNode("{\"value\":42}", "value");
        assertEquals(42, node.intValue());
    }

    @Test
    void testParseJsonArray_parsesJsonArray() {
        String json = """
                ["A", "B", "C"]
                """;

        List<String> list = JsonUtil.parseList(json, String.class);
        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    void testParseJsonArray_parsesJsonArrayWithMixedTypes() {
        String json = """
                [1, "B", true]
                """;
        List<Object> list = JsonUtil.parseList(json, Object.class);
        assertEquals(3, list.size());
        assertEquals(1, list.get(0));
        assertEquals("B", list.get(1));
        assertEquals(true, list.get(2));
    }

    @Test
    void testParseJsonArray_parsesJsonArrayWithNestedArray() {
        String json = """
                [
                {"name" : "A"},
                {"name" : "B"},
                {"name" : "C"}
                ]
                """;
        List<Person> list = JsonUtil.parseList(json, Person.class);
        assertEquals(3, list.size());
        assertEquals("A", list.get(0).name);
        assertEquals("B", list.get(1).name);
        assertEquals("C", list.get(2).name);
    }
}

@Data
class Person {
    public String name;
}
