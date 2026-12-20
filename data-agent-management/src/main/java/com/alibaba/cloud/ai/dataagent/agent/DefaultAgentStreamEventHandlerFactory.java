package com.alibaba.cloud.ai.dataagent.agent;

import org.springframework.stereotype.Component;

@Component
final class DefaultAgentStreamEventHandlerFactory implements AgentStreamEventHandlerFactory {
    @Override
    public AgentStreamEventHandler create(ExecutionMode mode) {
        return mode == ExecutionMode.EVALUATION ? new EvaluationStreamEventHandler() : new NormalChatStreamEventHandler();
    }
}
