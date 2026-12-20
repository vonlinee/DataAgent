package com.alibaba.cloud.ai.dataagent.agent;

import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

/**
 * Collects raw AgentScope events for offline evaluation.
 */
public final class EvaluationStreamEventHandler implements AgentStreamEventHandler {
    private static final ConcurrentHashMap<String, EvaluationStreamEventHandler> ACTIVE = new ConcurrentHashMap<>();
    private final List<AgentEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void onStarted(RunState state) {
        ACTIVE.put(state.threadId, this);
    }

    @Override
    public void onEvent(RunState state, AgentEvent event) {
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

    @Override
    public void onCompleted(RunState state, AgentResultEvent result) {
    }

    public List<AgentEvent> events() {
        return List.copyOf(events);
    }

    public String summary() {
        return events.stream().map(e -> e.getType().name()).reduce((a, b) -> a + "," + b).orElse("");
    }

    public List<String> traceLines() {
        return IntStream.range(0, events.size()).mapToObj(i -> i + "|" + events.get(i).getType().name()).toList();
    }

    public static String takeSummary(String threadId) {
        EvaluationStreamEventHandler handler = ACTIVE.remove(threadId);
        return handler == null ? "" : handler.summary();
    }

    public static List<String> takeTrace(String threadId) {
        EvaluationStreamEventHandler handler = ACTIVE.remove(threadId);
        return handler == null ? List.of() : handler.traceLines();
    }
}
