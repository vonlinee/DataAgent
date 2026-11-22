ALTER TABLE business_knowledge
    ADD COLUMN sql_fragment VARCHAR(500) NOT NULL DEFAULT '';

COMMENT ON COLUMN business_knowledge.sql_fragment IS '相关的SQL片段';
