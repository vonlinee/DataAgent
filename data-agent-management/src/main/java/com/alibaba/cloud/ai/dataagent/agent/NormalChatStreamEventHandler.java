package com.alibaba.cloud.ai.dataagent.agent;

import com.alibaba.cloud.ai.dataagent.enums.TextType;
import io.agentscope.core.event.*;

/**
 * Default handler that preserves the interactive SSE protocol.
 */
final class NormalChatStreamEventHandler implements AgentStreamEventHandler {
    @Override
    public void onEvent(RunState state, AgentEvent event) {
        AgentEventType type = event.getType();
        if (type == AgentEventType.THINKING_BLOCK_DELTA) {
            ThinkingBlockDeltaEvent e = (ThinkingBlockDeltaEvent) event;
            state.emitNode(ReActEventType.THINKING, "Thinking", value(e.getBlockId(), "thinking"), e.getDelta());
        } else if (type == AgentEventType.TOOL_CALL_START) {
            ToolCallStartEvent e = (ToolCallStartEvent) event;
            state.emitNode(ReActEventType.TOOL_CALL, "ToolCall", state.toolStepId(e.getToolCallId(), e.getReplyId(), "tool-call"), "正在调用工具：" + value(e.getToolCallName(), "未知工具"));
        } else if (type == AgentEventType.TOOL_CALL_DELTA) {
            ToolCallDeltaEvent e = (ToolCallDeltaEvent) event;
            state.emitNode(ReActEventType.TOOL_CALL, "ToolCall", state.toolStepId(e.getToolCallId(), e.getReplyId(), "tool-call"), e.getDelta(), TextType.JSON.name());
        } else if (type == AgentEventType.TOOL_RESULT_START) {
            ToolResultStartEvent e = (ToolResultStartEvent) event;
            state.emitNode(ReActEventType.TOOL_RESULT, "ToolResult", state.toolStepId(e.getToolCallId(), e.getReplyId(), "tool-result"), "工具返回结果");
        } else if (type == AgentEventType.TOOL_RESULT_TEXT_DELTA) {
            ToolResultTextDeltaEvent e = (ToolResultTextDeltaEvent) event;
            state.emitNode(ReActEventType.TOOL_RESULT, "ToolResult", state.toolStepId(e.getToolCallId(), e.getReplyId(), "tool-result"), e.getDelta(), DataAgent.inferTextType(e.getDelta()));
        } else if (type == AgentEventType.TEXT_BLOCK_DELTA) {
            TextBlockDeltaEvent e = (TextBlockDeltaEvent) event;
            if (e.getDelta() != null) {
                state.answer.append(e.getDelta());
                state.emitNode(ReActEventType.ASSISTANT, "Assistant", value(e.getBlockId(), "assistant"), e.getDelta());
            }
        } else if (type == AgentEventType.AGENT_RESULT) {
            AgentResultEvent e = (AgentResultEvent) event;
            String answer = e.getResult() == null ? null : e.getResult().getTextContent();
            if (answer != null && !answer.isBlank()) {
                state.answer.setLength(0);
                state.answer.append(answer);
            }
        }
    }

    private static String value(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
