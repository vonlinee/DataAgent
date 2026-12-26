-- Add persisted visual workflow definition to agents.
ALTER TABLE agent ADD COLUMN workflow_definition TEXT NULL COMMENT '可视化工作流定义JSON';
