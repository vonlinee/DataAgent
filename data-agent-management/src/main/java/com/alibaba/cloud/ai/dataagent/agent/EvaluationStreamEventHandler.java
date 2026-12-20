package com.alibaba.cloud.ai.dataagent.agent;

import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Collects raw AgentScope events for offline evaluation. */
public final class EvaluationStreamEventHandler implements AgentStreamEventHandler {
    private final List<AgentEvent> events = new CopyOnWriteArrayList<>();
    @Override public void onEvent(RunState state, AgentEvent event) {
        events.add(event);
        if (event instanceof io.agentscope.core.event.TextBlockDeltaEvent text && text.getDelta() != null) {
            state.answer.append(text.getDelta());
        }
        if (event instanceof AgentResultEvent result && result.getResult() != null
                && result.getResult().getTextContent() != null) {
            state.answer.setLength(0);
            state.answer.append(result.getResult().getTextContent());
        }
    }
    @Override public void onCompleted(RunState state, AgentResultEvent result) { }
    public List<AgentEvent> events() { return List.copyOf(events); }
}
