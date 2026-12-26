package com.alibaba.cloud.ai.dataagent.mapper;

import com.alibaba.cloud.ai.dataagent.workflow.model.WorkflowEdgeInsert;
import com.alibaba.cloud.ai.dataagent.workflow.model.WorkflowNodeInsert;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface WorkflowGraphMapper {

    List<Map<String, Object>> findNodes(@Param("agentId") Long agentId);

    List<Map<String, Object>> findEdges(@Param("agentId") Long agentId);

    int deleteEdges(@Param("agentId") Long agentId);

    int deleteNodes(@Param("agentId") Long agentId);

    int insertNode(WorkflowNodeInsert node);

    int insertEdge(WorkflowEdgeInsert edge);
}

