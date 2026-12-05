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
package com.alibaba.cloud.ai.dataagent.service.datasource.impl

import com.alibaba.cloud.ai.dataagent.mapper.AgentDatasourceMapper
import com.alibaba.cloud.ai.dataagent.mapper.AgentDatasourceTablesMapper
import com.alibaba.cloud.ai.dataagent.entity.AgentDatasource
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceService
import com.alibaba.cloud.ai.dataagent.service.schema.SchemaService
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class AgentDatasourceAssociationTest {

	@Mock
	private lateinit var datasourceService: DatasourceService

	@Mock
	private lateinit var schemaService: SchemaService

	@Mock
	private lateinit var agentDatasourceMapper: AgentDatasourceMapper

	@Mock
	private lateinit var tablesMapper: AgentDatasourceTablesMapper

	@Test
	fun `adding a missing datasource does not disable current associations`() {
		`when`(datasourceService.getDatasourceById(8)).thenReturn(null)
		val service = AgentDatasourceServiceImpl(
			datasourceService,
			schemaService,
			agentDatasourceMapper,
			tablesMapper,
		)

		assertThrows(IllegalArgumentException::class.java) {
			service.addDatasourceToAgent(3L, 8)
		}
		verify(agentDatasourceMapper, never()).disableAllByAgentId(3L)
	}

	@Test
	fun `removing the active datasource activates a remaining association`() {
		val active = AgentDatasource().apply {
			datasourceId = 8
			isActive = 1
		}
		val remaining = AgentDatasource().apply {
			datasourceId = 9
			isActive = 0
		}
		`when`(agentDatasourceMapper.selectByAgentIdAndDatasourceId(3L, 8)).thenReturn(active)
		`when`(agentDatasourceMapper.selectByAgentId(3L)).thenReturn(listOf(remaining))
		val service = AgentDatasourceServiceImpl(
			datasourceService,
			schemaService,
			agentDatasourceMapper,
			tablesMapper,
		)

		service.removeDatasourceFromAgent(3L, 8)

		verify(agentDatasourceMapper).removeRelation(3L, 8)
		verify(agentDatasourceMapper).enableRelation(3L, 9)
	}
}
