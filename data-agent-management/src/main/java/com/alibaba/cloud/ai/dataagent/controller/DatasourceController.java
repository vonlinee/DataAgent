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
package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.dto.datasource.DatasourceTypeDTO;
import com.alibaba.cloud.ai.dataagent.dto.datasource.UpdateDatasourceCommentsDTO;
import com.alibaba.cloud.ai.dataagent.dto.schema.CreateLogicalRelationDTO;
import com.alibaba.cloud.ai.dataagent.dto.schema.UpdateLogicalRelationDTO;
import com.alibaba.cloud.ai.dataagent.bo.schema.ColumnInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.TableInfoBO;
import com.alibaba.cloud.ai.dataagent.entity.Datasource;
import com.alibaba.cloud.ai.dataagent.entity.LogicalRelation;
import com.alibaba.cloud.ai.dataagent.enums.BizDataSourceTypeEnum;
import com.alibaba.cloud.ai.dataagent.exceptions.InternalServerException;
import com.alibaba.cloud.ai.dataagent.exceptions.InvalidInputException;
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceService;
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceCommentService;
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceMetadataService;
import com.alibaba.cloud.ai.dataagent.vo.ApiResponse;
import com.alibaba.cloud.ai.dataagent.vo.PageResult;
import com.alibaba.cloud.ai.dataagent.vo.DatasourceConnectionTestResult;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// todo: 不要吞掉所有异常，可以直接抛出，写一个Advice拦截异常并做日志
@Slf4j
@RestController
@RequestMapping("/api/datasource")
@CrossOrigin(origins = "*")
public class DatasourceController {

	private final DatasourceService datasourceService;

	private final DatasourceMetadataService datasourceMetadataService;

	private final DatasourceCommentService datasourceCommentService;

	/**
	 * Keep the legacy constructor available for existing controller tests and
	 * integrations.
	 */
	public DatasourceController(DatasourceService datasourceService) {
		this(datasourceService, null, null);
	}

	/** Keep the two-argument constructor available for existing controller tests. */
	public DatasourceController(DatasourceService datasourceService,
			DatasourceMetadataService datasourceMetadataService) {
		this(datasourceService, datasourceMetadataService, null);
	}

	@Autowired
	public DatasourceController(DatasourceService datasourceService,
			DatasourceMetadataService datasourceMetadataService, DatasourceCommentService datasourceCommentService) {
		this.datasourceService = datasourceService;
		this.datasourceMetadataService = datasourceMetadataService;
		this.datasourceCommentService = datasourceCommentService;
	}

	/**
	 * Get all data source list
	 */
	@GetMapping("/types")
	public ApiResponse<List<DatasourceTypeDTO>> getDatasourceTypes() {
		// 定义标准的 JDBC 数据源类型
		List<BizDataSourceTypeEnum> standardTypes = Arrays.asList(BizDataSourceTypeEnum.MYSQL,
				BizDataSourceTypeEnum.POSTGRESQL, BizDataSourceTypeEnum.DAMENG, BizDataSourceTypeEnum.SQL_SERVER,
				BizDataSourceTypeEnum.ORACLE, BizDataSourceTypeEnum.HIVE);

		List<DatasourceTypeDTO> types = standardTypes.stream()
			.map(type -> DatasourceTypeDTO.builder()
				.code(type.getCode())
				.typeName(type.getTypeName())
				.dialect(type.getDialect())
				.protocol(type.getProtocol())
				.displayName(type.getDialect()) // 使用 dialect 作为显示名称
				.build())
			.collect(Collectors.toList());

		return ApiResponse.success("获取数据源类型成功", types);
	}

	/**
	 * Get all data source list
	 */
	@GetMapping
	public List<Datasource> getAllDatasource(@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "type", required = false) String type) {

		List<Datasource> result;

		if (StringUtils.isNotBlank(status)) {
			result = datasourceService.getDatasourceByStatus(status);
		}
		else if (StringUtils.isNotBlank(type)) {
			result = datasourceService.getDatasourceByType(type);
		}
		else {
			result = datasourceService.getAllDatasource();
		}

		return result;
	}

	/**
	 * Get data source details by ID
	 */
	@GetMapping("/{id}")
	public Datasource getDatasourceById(@PathVariable Integer id) {
		return checkDatasourceExists(id);
	}

	@GetMapping("/{id}/tables")
	public List<String> getDatasourceTables(@PathVariable Integer id) {
		checkDatasourceExists(id);
		try {
			return datasourceService.getDatasourceTables(id);
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	@GetMapping("/{id}/tables/details")
	public List<TableInfoBO> getDatasourceTableDetails(@PathVariable Integer id) {
		checkDatasourceExists(id);
		try {
			return datasourceMetadataService.getDatasourceTableDetails(id);
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	/**
	 * Return table details with comments/types captured by the last Schema
	 * initialization.
	 */
	@GetMapping("/{id}/tables/initialized-details")
	public List<TableInfoBO> getInitializedDatasourceTableDetails(@PathVariable Integer id) {
		checkDatasourceExists(id);
		try {
			return datasourceMetadataService.getInitializedDatasourceTableDetails(id);
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	@GetMapping("/{id}/tables/initialized-details/page")
	public PageResult<TableInfoBO> getInitializedDatasourceTableDetailsPage(@PathVariable Integer id,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "type", defaultValue = "all") String type,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
		checkDatasourceExists(id);
		try {
			return datasourceMetadataService.getInitializedDatasourceTableDetails(id, keyword, type, page, pageSize);
		}
		catch (Exception e) {
			throw new InternalServerException("获取数据表分页详情失败：" + e.getMessage());
		}
	}

	/**
	 * Create data source
	 */
	@PostMapping
	public Datasource createDatasource(@RequestBody Datasource datasource) {
		try {
			return datasourceService.createDatasource(datasource);
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	/**
	 * Update data source
	 */
	@PutMapping("/{id}")
	public Datasource updateDatasource(@PathVariable Integer id, @RequestBody Datasource datasource) {
		checkDatasourceExists(id);
		try {
			return datasourceService.updateDatasource(id, datasource);
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	/**
	 * Delete data source
	 */
	@DeleteMapping("/{id}")
	public ApiResponse<String> deleteDatasource(@PathVariable Integer id) {
		try {
			checkDatasourceExists(id);
			datasourceService.deleteDatasource(id);
			return ApiResponse.success("数据源删除成功", "删除成功");
		} catch (ResponseStatusException e) {
			throw new InvalidInputException(e.getMessage());
		} catch (Exception e) {
			throw new InternalServerException("删除失败：" + e.getMessage());
		}
	}

	/**
	 * Test data source connection
	 */
	@PostMapping("/{id}/test")
	public ApiResponse<String> testConnection(@PathVariable Integer id) {
		try {
			boolean success = datasourceService.testConnection(id);
			return success ? ApiResponse.success("连接测试成功") : ApiResponse.error("连接测试失败");
		}
		catch (Exception e) {
			throw new InternalServerException("测试失败：" + e.getMessage());
		}
	}

	/**
	 * Test an unsaved or edited datasource configuration and return server metadata.
	 */
	@PostMapping("/test")
	public ApiResponse<DatasourceConnectionTestResult> testConnection(@RequestBody Datasource datasource) {
		try {
			DatasourceConnectionTestResult result = datasourceService.testConnection(datasource);
			return ApiResponse.success("连接测试成功", result);
		} catch (Exception e) {
			log.warn("Datasource connection test failed: {}", e.getMessage());
			return ApiResponse.error("连接测试失败：" + e.getMessage());
		}
	}

	/**
	 * 获取数据源表的字段列表
	 */
	@GetMapping("/{id}/tables/{tableName}/columns")
	public ApiResponse<List<String>> getTableColumns(@PathVariable Integer id, @PathVariable String tableName) {
		try {
			List<String> columns = datasourceService.getTableColumns(id, tableName);
			return ApiResponse.success("获取字段列表成功", columns);
		} catch (Exception e) {
			throw new InternalServerException("获取字段列表失败：" + e.getMessage());
		}
	}

	@GetMapping("/{id}/tables/{tableName}/columns/details")
	public ApiResponse<List<ColumnInfoBO>> getTableColumnDetails(@PathVariable Integer id,
			@PathVariable String tableName, @RequestParam(value = "schema", required = false) String schemaName) {
		try {
			List<ColumnInfoBO> columns = datasourceMetadataService.getTableColumnDetails(id, tableName, schemaName);
			return ApiResponse.success("获取字段详情成功", columns);
		} catch (Exception e) {
			throw new InternalServerException("获取字段详情失败：" + e.getMessage());
		}
	}

	/**
	 * Return the column snapshot captured by Schema initialization without touching the
	 * business database.
	 */
	@GetMapping("/{id}/tables/{tableName}/columns/initialized-details")
	public ApiResponse<List<ColumnInfoBO>> getInitializedTableColumnDetails(@PathVariable Integer id,
			@PathVariable String tableName, @RequestParam(value = "schema", required = false) String schemaName) {
		try {
			checkDatasourceExists(id);
			List<ColumnInfoBO> columns = datasourceMetadataService.getInitializedTableColumnDetails(id, tableName,
					schemaName);
			return ApiResponse.success("获取初始化字段详情成功", columns);
		} catch (Exception e) {
			throw new InternalServerException("获取初始化字段详情失败：" + e.getMessage());
		}
	}

	@GetMapping("/{id}/tables/{tableName}/columns/initialized-details/page")
	public PageResult<ColumnInfoBO> getInitializedTableColumnDetailsPage(@PathVariable Integer id,
			@PathVariable String tableName, @RequestParam(value = "schema", required = false) String schemaName,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "dataType", required = false) String dataType,
			@RequestParam(value = "constraint", defaultValue = "all") String constraint,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
		checkDatasourceExists(id);
		try {
			return datasourceMetadataService.getInitializedTableColumnDetails(id, tableName, schemaName, keyword, dataType,
					constraint, page, pageSize);
		} catch (Exception e) {
			throw new InternalServerException("获取字段分页详情失败：" + e.getMessage());
		}
	}

	@GetMapping("/{id}/tables/{tableName}/columns/initialized-details/types")
	public List<String> getInitializedTableColumnTypes(@PathVariable Integer id, @PathVariable String tableName,
			@RequestParam(value = "schema", required = false) String schemaName) {
		checkDatasourceExists(id);
		return datasourceMetadataService.getInitializedTableColumnTypes(id, tableName, schemaName);
	}

	/**
	 * Update table and column comments in the DataAgent metadata snapshot in one batch.
	 */
	@PutMapping("/{id}/comments")
	public ApiResponse<Void> updateComments(@PathVariable Integer id,
			@Valid @RequestBody UpdateDatasourceCommentsDTO request) {
		checkDatasourceExists(id);
		try {
			datasourceCommentService.updateComments(id, request);
			return ApiResponse.success("数据源元数据注释更新成功");
		} catch (UnsupportedOperationException exception) {
			throw new InvalidInputException(exception.getMessage());
		} catch (Exception exception) {
			log.error("Failed to update comments for datasource: {}", id, exception);
			throw new InternalServerException("数据源元数据注释更新失败：" + exception.getMessage());
		}
	}

	/**
	 * 获取数据源的逻辑外键列表
	 */
	@GetMapping("/{id}/logical-relations")
	public ApiResponse<List<LogicalRelation>> getLogicalRelations(@PathVariable(value = "id") Integer datasourceId) {
		try {
			List<LogicalRelation> logicalRelations = datasourceService.getLogicalRelations(datasourceId);
			return ApiResponse.success("success get logical relations", logicalRelations);
		} catch (Exception e) {
			log.error("Failed to get logical relations for datasource: {}", datasourceId, e);
			throw new InternalServerException("获取逻辑外键失败：" + e.getMessage());
		}
	}

	/**
	 * 添加逻辑外键
	 */
	@PostMapping("/{id}/logical-relations")
	public ApiResponse<LogicalRelation> addLogicalRelation(@PathVariable(value = "id") Integer datasourceId,
			@Valid @RequestBody CreateLogicalRelationDTO dto) {
		try {
			LogicalRelation logicalRelation = LogicalRelation.builder()
				.sourceTableName(dto.getSourceTableName())
				.sourceColumnName(dto.getSourceColumnName())
				.targetTableName(dto.getTargetTableName())
				.targetColumnName(dto.getTargetColumnName())
				.relationType(dto.getRelationType())
				.description(dto.getDescription())
				.build();

			LogicalRelation created = datasourceService.addLogicalRelation(datasourceId, logicalRelation);
			return ApiResponse.success("success create logical relation", created);
		} catch (Exception e) {
			log.error("Failed to add logical relation for datasource: {}", datasourceId, e);
			throw new InternalServerException("添加逻辑外键失败：" + e.getMessage());
		}
	}

	/**
	 * 更新逻辑外键
	 */
	@PutMapping("/{id}/logical-relations/{relationId}")
	public ApiResponse<LogicalRelation> updateLogicalRelation(@PathVariable(value = "id") Integer datasourceId,
			@PathVariable Integer relationId, @RequestBody UpdateLogicalRelationDTO dto) {
		try {
			LogicalRelation logicalRelation = LogicalRelation.builder()
				.sourceTableName(dto.getSourceTableName())
				.sourceColumnName(dto.getSourceColumnName())
				.targetTableName(dto.getTargetTableName())
				.targetColumnName(dto.getTargetColumnName())
				.relationType(dto.getRelationType())
				.description(dto.getDescription())
				.build();

			LogicalRelation updated = datasourceService.updateLogicalRelation(datasourceId, relationId,
					logicalRelation);
			return ApiResponse.success("success update logical relation", updated);
		}
		catch (Exception e) {
			log.error("Failed to update logical relation {} for datasource: {}", relationId, datasourceId, e);
			throw new InternalServerException("更新逻辑外键失败：" + e.getMessage());
		}
	}

	/**
	 * 删除逻辑外键
	 */
	@DeleteMapping("/{id}/logical-relations/{relationId}")
	public ApiResponse<Void> deleteLogicalRelation(@PathVariable(value = "id") Integer datasourceId,
			@PathVariable Integer relationId) {
		try {
			datasourceService.deleteLogicalRelation(datasourceId, relationId);
			return ApiResponse.success("success delete logical relation");
		}
		catch (Exception e) {
			log.error("Failed to delete logical relation {} for datasource: {}", relationId, datasourceId, e);
			throw new InternalServerException("删除逻辑外键失败：" + e.getMessage());
		}
	}

	/**
	 * 批量保存逻辑外键（替换现有的所有外键）
	 */
	@PutMapping("/{id}/logical-relations")
	public ApiResponse<List<LogicalRelation>> saveLogicalRelations(@PathVariable(value = "id") Integer datasourceId,
			@RequestBody List<LogicalRelation> logicalRelations) {
		try {
			List<LogicalRelation> saved = datasourceService.saveLogicalRelations(datasourceId, logicalRelations);
			return ApiResponse.success("success save logical relations", saved);
		}
		catch (Exception e) {
			log.error("Failed to save logical relations for datasource: {}", datasourceId, e);
			throw new InternalServerException("批量保存逻辑外键失败：" + e.getMessage());
		}
	}

	private Datasource checkDatasourceExists(Integer id) {
		Datasource datasource = datasourceService.getDatasourceById(id);
		if (datasource == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Datasource: [%s] not found".formatted(id));
		}
		return datasource;
	}

}
