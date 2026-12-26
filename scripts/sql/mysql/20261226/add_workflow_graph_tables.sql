CREATE TABLE agent_workflow_node (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 agent_id BIGINT NOT NULL COMMENT '关联Agent',
 node_id VARCHAR(128) NOT NULL COMMENT '图节点ID',
 node_type VARCHAR(64) NOT NULL COMMENT '节点类型',
 node_name VARCHAR(255) NOT NULL COMMENT '节点名称',
 position_x DOUBLE NOT NULL DEFAULT 0 COMMENT '画布X坐标',
 position_y DOUBLE NOT NULL DEFAULT 0 COMMENT '画布Y坐标',
 config_json TEXT COMMENT '节点配置JSON',
 sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
 UNIQUE KEY uk_agent_node(agent_id,node_id)
) ENGINE=InnoDB COMMENT='Agent工作流节点';
CREATE TABLE agent_workflow_edge (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 agent_id BIGINT NOT NULL COMMENT '关联Agent',
 edge_id VARCHAR(128) NOT NULL COMMENT '图边ID',
 source_node_id VARCHAR(128) NOT NULL COMMENT '源节点',
 target_node_id VARCHAR(128) NOT NULL COMMENT '目标节点',
 edge_type VARCHAR(64) DEFAULT 'default' COMMENT '边类型',
 condition_expression TEXT COMMENT '条件表达式',
 UNIQUE KEY uk_agent_edge(agent_id,edge_id)
) ENGINE=InnoDB COMMENT='Agent工作流边';
