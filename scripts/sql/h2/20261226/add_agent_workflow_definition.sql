-- Add persisted visual workflow definition to agents.
ALTER TABLE agent ADD COLUMN workflow_definition CLOB;
COMMENT ON COLUMN agent.workflow_definition IS '可视化工作流定义JSON';
