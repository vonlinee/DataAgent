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
package com.alibaba.cloud.ai.dataagent.service.datasource.impl;

import com.alibaba.cloud.ai.dataagent.bo.schema.ColumnInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.TableInfoBO;
import com.alibaba.cloud.ai.dataagent.dto.datasource.DatasourceTableColumnQuery;
import com.alibaba.cloud.ai.dataagent.mapper.AgentDatasourceTablesMapper;
import com.alibaba.cloud.ai.dataagent.mapper.DatasourceTableColumnMapper;
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceTableMetadataStore;
import com.alibaba.cloud.ai.dataagent.vo.PageResult;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** JDBC-backed implementation of the datasource metadata snapshot store. */
@Service
@RequiredArgsConstructor
public class DatasourceTableMetadataStoreImpl implements DatasourceTableMetadataStore {

	private final DatasourceTableColumnMapper columnMapper;

	private final AgentDatasourceTablesMapper tablesMapper;

	/** Replace the complete datasource snapshot with the latest initialization result. */
	@Override
	@Transactional
	public void save(Integer datasourceId, List<TableInfoBO> tables) {
		if (datasourceId == null || tables == null) {
			return;
		}
		deleteByDatasource(datasourceId);
		for (TableInfoBO table : tables) {
			if (table == null || StringUtils.isBlank(table.getName())) {
				continue;
			}
			// Keep the unique key deterministic for drivers that do not expose a schema.
			if (table.getSchema() == null) {
				table.setSchema("");
			}
			List<ColumnInfoBO> columns = table.getColumns() == null ? List.of() : table.getColumns();
			for (int index = 0; index < columns.size(); index++) {
				columnMapper.insert(datasourceId, table, columns.get(index), index + 1);
			}
			// Keep the existing selection table useful to the table browser and avoid a second metadata model.
			tablesMapper.updateTableMetadataByDatasourceId(datasourceId, table.getName(), table.getSchema(),
				table.getDescription(), table.getType());
		}
	}

	/** Remove the previous complete snapshot before writing the new initialization result. */
	@Override
	public void deleteByDatasource(Integer datasourceId) {
		if (datasourceId != null) {
			columnMapper.deleteByDatasource(datasourceId);
		}
	}

	@Override
	public List<TableInfoBO> findTables(Integer datasourceId) {
		return tablesMapper.getTableMetadataByDatasourceId(datasourceId);
	}

	@Override
	public PageResult<TableInfoBO> findTables(Integer datasourceId, String keyword, String type, int pageNum,
			int pageSize) {
		List<TableInfoBO> data = tablesMapper.getTableMetadataPage(datasourceId, keyword, type, pageSize,
			(pageNum - 1) * pageSize);
		long total = tablesMapper.countTableMetadata(datasourceId, keyword, type);
		PageResult<TableInfoBO> result = new PageResult<>(data, total, pageNum, pageSize, null);
		result.calculateTotalPages();
		return result;
	}

	/** Return cached table metadata keyed by normalized schema and table name. */
	@Override
	public Map<String, TableInfoBO> findTablesAsMap(Integer datasourceId) {
		if (datasourceId == null) {
			return Collections.emptyMap();
		}
		return tablesMapper.getTableMetadataByDatasourceId(datasourceId)
			.stream()
			.filter(table -> StringUtils.isNotBlank(table.getName()))
			.collect(Collectors.toMap(table -> tableKey(table.getSchema(), table.getName()), Function.identity(),
				(existing, ignored) -> existing, LinkedHashMap::new));
	}

	@Override
	public List<TableInfoBO> findTableAndColumns(Collection<Integer> dataSourceIds) {
		if (dataSourceIds == null || dataSourceIds.isEmpty()) {
			return List.of();
		}

		List<TableInfoBO> tablesWithColumns = new ArrayList<>();
		dataSourceIds.stream()
				.filter(Objects::nonNull)
				.distinct()
				.forEach(dataSourceId -> findTablesAsMap(dataSourceId)
			.values()
			.stream()
			.filter(table -> table != null && StringUtils.isNotBlank(table.getName()))
			.forEach(table -> {
				table.setDataSourceId(dataSourceId);
				List<ColumnInfoBO> columns = findColumns(DatasourceTableColumnQuery.builder()
					.datasourceId(dataSourceId)
					.schemaName(table.getSchema())
					.tableName(table.getName())
					.build());
				table.setColumns(columns == null ? List.of() : columns);
				tablesWithColumns.add(table);
			}));
		return tablesWithColumns;
	}

	/** Read initialized columns using both schema and table name to avoid cross-schema collisions. */
	@Override
	public List<ColumnInfoBO> findColumns(DatasourceTableColumnQuery query) {
		if (query == null) {
			return List.of();
		}
		List<ColumnInfoBO> columns = columnMapper.findByQuery(query);
		return columns == null ? List.of() : columns;
	}

	@Override
	public long countColumns(DatasourceTableColumnQuery query) {
		return query == null ? 0 : columnMapper.countByQuery(query);
	}

	@Override
	public List<String> findColumnTypes(Integer datasourceId, String tableName, String schemaName) {
		return columnMapper.findColumnTypes(datasourceId, StringUtils.defaultString(schemaName), tableName);
	}

	private String tableKey(String schemaName, String tableName) {
		return (schemaName == null ? "" : schemaName.trim().toLowerCase(java.util.Locale.ROOT)) + "."
				+ (tableName == null ? "" : tableName.trim().toLowerCase(java.util.Locale.ROOT));
	}

}
