package com.alibaba.cloud.ai.dataagent.agent;

/**
 * Selects a stream handler for an execution mode.
 */
public interface AgentStreamEventHandlerFactory {
    AgentStreamEventHandler create(ExecutionMode mode);

    enum ExecutionMode {CHAT, EVALUATION}
}
