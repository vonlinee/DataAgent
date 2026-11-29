ALTER TABLE model_config
    ADD COLUMN thinking_budget INT NOT NULL DEFAULT 4096;

COMMENT ON COLUMN model_config.thinking_budget IS '深度思考预算令牌数';
