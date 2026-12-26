CREATE TABLE agent_workflow_node (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 agent_id BIGINT NOT NULL,
 node_id VARCHAR(128) NOT NULL,
 node_type VARCHAR(64) NOT NULL,
 node_name VARCHAR(255) NOT NULL,
 position_x DOUBLE NOT NULL DEFAULT 0,
 position_y DOUBLE NOT NULL DEFAULT 0,
 config_json CLOB,
 sort_order INT NOT NULL DEFAULT 0,
 CONSTRAINT uk_agent_node UNIQUE(agent_id,node_id)
);
COMMENT ON TABLE agent_workflow_node IS 'Agent工作流节点';
CREATE TABLE agent_workflow_edge (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 agent_id BIGINT NOT NULL,
 edge_id VARCHAR(128) NOT NULL,
 source_node_id VARCHAR(128) NOT NULL,
 target_node_id VARCHAR(128) NOT NULL,
 edge_type VARCHAR(64) DEFAULT 'default',
 condition_expression CLOB,
 CONSTRAINT uk_agent_edge UNIQUE(agent_id,edge_id)
);
COMMENT ON TABLE agent_workflow_edge IS 'Agent工作流边';
