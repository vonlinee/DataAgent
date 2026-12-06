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
package com.alibaba.cloud.ai.dataagent.service.datasource;

import com.alibaba.cloud.ai.dataagent.bo.schema.ColumnInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.TableInfoBO;
import java.util.List;
import com.alibaba.cloud.ai.dataagent.vo.PageResult;

/** Read-only metadata contract for the datasource table browser. */
public interface DatasourceMetadataService {

	/**
	 * 获取数据源的表信息
	 *
	 * @param datasourceId 数据源ID
	 * @return 表信息列表
	 * @throws Exception Exception
	 */
	List<TableInfoBO> getDatasourceTableDetails(Integer datasourceId) throws Exception;

	/** Return table details merged with the metadata captured during initialization. */
	List<TableInfoBO> getInitializedDatasourceTableDetails(Integer datasourceId) throws Exception;

	PageResult<TableInfoBO> getInitializedDatasourceTableDetails(Integer datasourceId, String keyword, String type,
			int pageNum, int pageSize) throws Exception;

	/** Backward-compatible column lookup for callers that do not have a schema name. */
	default List<ColumnInfoBO> getTableColumnDetails(Integer datasourceId, String tableName) throws Exception {
		return getTableColumnDetails(datasourceId, tableName, null);
	}

	List<ColumnInfoBO> getTableColumnDetails(Integer datasourceId, String tableName, String schemaName) throws Exception;

	/** Return only initialized column metadata; this method never queries the business database. */
	List<ColumnInfoBO> getInitializedTableColumnDetails(Integer datasourceId, String tableName, String schemaName)
			throws Exception;

	PageResult<ColumnInfoBO> getInitializedTableColumnDetails(Integer datasourceId, String tableName, String schemaName,
			String keyword, String dataType, String constraint, int pageNum, int pageSize) throws Exception;

	List<String> getInitializedTableColumnTypes(Integer datasourceId, String tableName, String schemaName);

}
