package com.alibaba.cloud.ai.dataagent.agent;

import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;

/**
 * Handles AgentScope stream events for one execution. Implementations must be per-run or stateless.
 */
public interface AgentStreamEventHandler {
    default void onStarted(RunState state) {
    }

    void onEvent(RunState state, AgentEvent event);

    default void onCompleted(RunState state, AgentResultEvent result) {
    }

    default void onError(RunState state, Throwable error) {
    }

    default void onCancelled(RunState state) {
    }
}
