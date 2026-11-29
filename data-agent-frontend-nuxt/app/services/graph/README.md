# 逻辑模块: graph

## 模块描述

图搜索服务，处理与后端的流式 (SSE) 交互，实现搜索过程的实时反馈

## 类 (Classes)

### Class: `GraphService`

图搜索业务逻辑处理类

#### 公开方法:

- `streamSearch`: 发起流式搜索请求 (SSE)

## 类型定义 (Interfaces)

### `GraphRequest`

**描述**: 图搜索服务，处理与后端的流式 (SSE) 交互，实现搜索过程的实时反馈

```typescript
export interface GraphRequest {
	/** 智能体 ID */
	agentId: string;
	/** 聊天记忆会话 ID */
	conversationId: string;
	/** Graph 运行 ID，仅在人工反馈恢复时复用 */
	threadId?: string;
	/** 用户查询语句 */
	query: string;
	/** 是否需要人工反馈 */
	humanFeedback: boolean;
	/** 人工反馈内容 */
	humanFeedbackContent?: string;
	/** 是否拒绝了之前的计划 */
	rejectedPlan: boolean;
	/** 是否仅执行 NL2SQL */
	nl2sqlOnly: boolean;
	/** 是否启用模型深度思考（Agentic 请求可选） */
	thinking?: boolean;
}
```

### `GraphNodeResponse`

**描述**: 图节点响应数据接口

```typescript
export interface GraphNodeResponse {
	/** 智能体 ID */
	agentId: string;
	/** 线程 ID */
	threadId: string;
	/** Workflow 事件语义 */
	eventType?: GraphEventType;
	/** 同一执行步骤的流式片段关联 ID */
	stepId?: string;
	/** 本次执行尝试次数 */
	attempt?: number;
	/** 当前执行的节点名称 */
	nodeName: string;
	/** 文本内容类型 */
	textType: TextType;
	/** 文本内容 */
	text: string;
	/** 是否发生错误 */
	error: boolean;
	/** 是否已完成 */
	complete: boolean;
}
```

`GraphEventType` 的 Workflow 值保持兼容：`NODE_OUTPUT`、`FINAL_ANSWER`、
`HUMAN_FEEDBACK_REQUIRED`。ReAct 的 `ReActStreamEvent` 和 `ReActEventType` 位于
`services/react`，事件值为 `THINKING`、`TOOL_CALL`、`TOOL_RESULT`、`FINAL_ANSWER`、
`ERROR`。

ReAct 中 `eventType` 表示事件语义，`stepId` 只用于关联同一事件的流式片段，
ReAct 不使用 Workflow 的 `nodeName` 字段；ReAct 前端通过 `eventType` 展示步骤语义，避免将 ReAct 事件误当作 Workflow 节点。

---

> 🤖 AI 提示: 逻辑实现请参考 `graph/index.ts`。
