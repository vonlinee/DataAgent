package com.alibaba.cloud.ai.dataagent.agent;

import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Collects raw AgentScope events for offline evaluation. */
public final class EvaluationStreamEventHandler implements AgentStreamEventHandler {
    private final List<AgentEvent> events = new CopyOnWriteArrayList<>();
    @Override public void onEvent(RunState state, AgentEvent event) { events.add(event); }
    @Override public void onCompleted(RunState state, AgentResultEvent result) { }
    public List<AgentEvent> events() { return List.copyOf(events); }
}
