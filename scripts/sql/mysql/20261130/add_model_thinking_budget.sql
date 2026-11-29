ALTER TABLE model_config
    ADD COLUMN thinking_budget INT NOT NULL DEFAULT 4096 COMMENT '深度思考预算令牌数' AFTER max_tokens;
