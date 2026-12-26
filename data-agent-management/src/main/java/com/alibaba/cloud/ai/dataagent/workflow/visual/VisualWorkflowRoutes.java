/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.cloud.ai.dataagent.workflow.visual;

import com.alibaba.cloud.ai.dataagent.properties.CodeExecutorProperties;
import com.alibaba.cloud.ai.dataagent.util.NodeBeanUtil;
import com.alibaba.cloud.ai.dataagent.workflow.dispatcher.*;
import com.alibaba.cloud.ai.dataagent.workflow.node.*;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;

import java.util.*;

import static com.alibaba.cloud.ai.dataagent.constant.Constant.*;
import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;
import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;

/**
 * 工作流图可视化路由配置：提供默认拓扑与按路由表重建工作流图的能力。
 *
 * <p>路由表是一个两层映射：「源节点 ID -> (分支键 -> 目标节点 ID)」。其中：
 * <ul>
 * <li>固定边使用 {@link #FIXED_EDGE_KEY}（空字符串）作为分支键；</li>
 * <li>条件边使用对应分发器（dispatcher）的返回值作为分支键，分支键集合必须与默认拓扑一致，
 * 可视化配置只能调整分支键指向的目标节点。</li>
 * </ul>
 *
 * <p>{@link #defaults()} 返回与 {@code DataAgentConfiguration#nl2sqlGraph} 完全一致的默认拓扑，
 * 可用于生成可视化配置模板；{@link #build(Map, StateGraph, NodeBeanUtil, CodeExecutorProperties)}
 * 在不新增节点和分支的前提下按路由表重建工作流图，节点 Bean 与分发器绑定保持不变，仅重定向每条
 * 边的目标节点。校验规则：源节点集合与分支键集合必须与默认拓扑一致；目标必须是已知节点或
 * {@code END}（不允许指向 {@code START}）；所有节点必须从 {@code START} 可达，且都能到达
 * {@code END}，保证重建后的图仍可编译执行。
 */
public final class VisualWorkflowRoutes {

    /**
     * 固定边在路由表中使用的分支键（空字符串）。条件边分支键为对应分发器的返回值。
     */
    public static final String FIXED_EDGE_KEY = "";

    private VisualWorkflowRoutes() {
    }

    /**
     * 返回默认工作流拓扑的路由表（有序）。
     *
     * <p>外层键为源节点 ID（含 {@code START}），内层键为分支键：固定边为 {@link #FIXED_EDGE_KEY}，
     * 条件边为对应分发器返回的目标节点 ID；内层值为该分支指向的目标节点 ID（默认与分支键一致）。
     *
     * <p>每次调用都会返回新的可变副本，调用方可基于该副本修改分支目标后，交给
     * {@link #build(Map, StateGraph, NodeBeanUtil, CodeExecutorProperties)} 重建工作流图。
     *
     * @return 与 {@code DataAgentConfiguration#nl2sqlGraph} 编排一致的有序默认拓扑
     */
    public static Map<String, Map<String, String>> defaults() {
        Map<String, Map<String, String>> topology = new LinkedHashMap<>();
        topology.put(START, fixedEdge(INTENT_RECOGNITION_NODE));
        topology.put(INTENT_RECOGNITION_NODE, conditionalEdges(EVIDENCE_RECALL_NODE, END));
        topology.put(EVIDENCE_RECALL_NODE, fixedEdge(QUERY_ENHANCE_NODE));
        topology.put(QUERY_ENHANCE_NODE, conditionalEdges(SCHEMA_RECALL_NODE, END));
        topology.put(SCHEMA_RECALL_NODE, conditionalEdges(TABLE_RELATION_NODE, END));
        topology.put(TABLE_RELATION_NODE, conditionalEdges(FEASIBILITY_ASSESSMENT_NODE, END, TABLE_RELATION_NODE));
        topology.put(FEASIBILITY_ASSESSMENT_NODE, conditionalEdges(PLANNER_NODE, END));
        topology.put(PLANNER_NODE, fixedEdge(PLAN_EXECUTOR_NODE));
        topology.put(PYTHON_GENERATE_NODE, fixedEdge(PYTHON_EXECUTE_NODE));
        topology.put(PYTHON_EXECUTE_NODE, conditionalEdges(PYTHON_ANALYZE_NODE, END, PYTHON_GENERATE_NODE));
        topology.put(PYTHON_ANALYZE_NODE, fixedEdge(PLAN_EXECUTOR_NODE));
        topology.put(PLAN_EXECUTOR_NODE, conditionalEdges(PLANNER_NODE, SQL_GENERATE_NODE, PYTHON_GENERATE_NODE,
                REPORT_GENERATOR_NODE, HUMAN_FEEDBACK_NODE, END));
        topology.put(HUMAN_FEEDBACK_NODE, conditionalEdges(PLANNER_NODE, PLAN_EXECUTOR_NODE, END, HUMAN_FEEDBACK_NODE));
        topology.put(REPORT_GENERATOR_NODE, fixedEdge(END));
        topology.put(SQL_GENERATE_NODE, conditionalEdges(SQL_GENERATE_NODE, END, SEMANTIC_CONSISTENCY_NODE));
        topology.put(SEMANTIC_CONSISTENCY_NODE, conditionalEdges(SQL_GENERATE_NODE, SQL_EXECUTE_NODE));
        topology.put(SQL_EXECUTE_NODE, conditionalEdges(SQL_GENERATE_NODE, PLAN_EXECUTOR_NODE));
        return topology;
    }

    /**
     * Metadata for every concrete node registered by DataAgentConfiguration.nl2sqlGraph.
     */
    public static List<Map<String, String>> nodeTypes() {
        return nodeIds(defaults()).stream().map(id -> Map.of("type", id, "label", id)).toList();
    }

    /**
     * Convert the canonical StateGraph topology to a positioned graph document.
     */
    public static Map<String, Object> defaultGraph() {
        Map<String, Map<String, String>> topology = defaults();
        Map<String, Integer> levels = new LinkedHashMap<>();
        Map<String, Integer> rows = new LinkedHashMap<>();
        levels.put(START, 0);
        rows.put(START, 0);
        for (int pass = 0; pass < nodeIds(topology).size(); pass++) {
            for (Map.Entry<String, Map<String, String>> entry : topology.entrySet()) {
                Integer level = levels.get(entry.getKey());
                if (level == null) continue;
                for (String target : entry.getValue().values()) {
                    if (END.equals(target) || START.equals(target) || levels.containsKey(target)) continue;
                    levels.put(target, level + 1);
                    rows.put(target, rows.entrySet().stream().filter(row -> row.getValue().equals(level + 1)).toList().size());
                }
            }
        }
        List<Map<String, Object>> nodes = new java.util.ArrayList<>();
        for (String id : nodeIds(topology)) {
            int level = levels.getOrDefault(id, 0);
            int row = rows.getOrDefault(id, 0);
            nodes.add(Map.of("id", id, "type", id, "label", id, "x", 80 + level * 240,
                    "y", 100 + row * 100, "config", Map.of()));
        }
        List<Map<String, Object>> edges = new java.util.ArrayList<>();
        for (Map.Entry<String, Map<String, String>> entry : topology.entrySet()) {
            for (Map.Entry<String, String> branch : entry.getValue().entrySet()) {
                if (!END.equals(branch.getValue())) {
                    edges.add(Map.of("id", entry.getKey() + "-" + branch.getKey(), "source", entry.getKey(),
                            "target", branch.getValue(), "type", "conditional", "condition", branch.getKey()));
                }
            }
        }
        return Map.of("nodes", nodes, "edges", edges);
    }

    /**
     * 按可视化路由表重建工作流图。
     *
     * <p>重建出的工作流图复用原图的名称、键策略（KeyStrategyFactory）与状态序列化器，并沿用全部
     * 既有节点 Bean 与条件边分发器绑定（含 SqlGenerateDispatcher 的 Spring Bean 绑定和
     * PythonExecutorDispatcher 的代码执行器配置），仅按路由表重定向每条边的目标节点。
     *
     * <p>路由表为 {@code null} 时等价于 {@link #defaults()}；校验失败（源节点或分支键集合与默认
     * 拓扑不一致、目标节点未知或指向 START、存在从 START 不可达的节点、存在无法到达 END 的节点）
     * 时抛出 {@link GraphStateException}，调用方应在启动阶段快速失败。
     *
     * @param routes   可视化路由表，为 {@code null} 时使用默认拓扑
     * @param original 代码编排出的原工作流图，提供名称、键策略与序列化器
     * @param beans    节点 Bean 工具，用于获取既有节点 Bean 与 SqlGenerateDispatcher
     * @param props    代码执行器配置，用于构建 PythonExecutorDispatcher
     * @return 按路由表重建出的工作流图
     * @throws GraphStateException 路由表校验失败或工作流图构建失败时抛出
     */
    public static StateGraph build(Map<String, Map<String, String>> routes, StateGraph original, NodeBeanUtil beans,
                                   CodeExecutorProperties props) throws GraphStateException {
        Objects.requireNonNull(original, "original graph must not be null");
        Objects.requireNonNull(beans, "nodeBeanUtil must not be null");
        Objects.requireNonNull(props, "codeExecutorProperties must not be null");
        Map<String, Map<String, String>> reference = defaults();
        Map<String, Map<String, String>> topology = (routes != null) ? routes : reference;
        validate(topology, reference);

        StateGraph graph = new StateGraph(original.getName(), original.getKeyStrategyFactory(),
                original.getStateSerializer());
        for (String nodeId : nodeIds(reference)) {
            graph.addNode(nodeId, beans.getNodeBeanAsync(nodeClass(nodeId)));
        }
        for (String source : reference.keySet()) {
            Map<String, String> branches = new LinkedHashMap<>(topology.get(source));
            if (branches.containsKey(FIXED_EDGE_KEY)) {
                graph.addEdge(source, branches.get(FIXED_EDGE_KEY));
            } else {
                graph.addConditionalEdges(source, dispatcher(source, beans, props), branches);
            }
        }
        return graph;
    }

    /**
     * 校验路由表：源节点集合与分支键集合必须与默认拓扑一致；目标必须是已知节点（不含 START）或
     * END；所有节点必须从 START 可达，且都能到达 END。
     *
     * @param topology  待校验的路由表
     * @param reference 默认拓扑
     * @throws GraphStateException 任一校验规则不满足时抛出
     */
    private static void validate(Map<String, Map<String, String>> topology, Map<String, Map<String, String>> reference)
            throws GraphStateException {
        if (!topology.keySet().equals(reference.keySet())) {
            throw new GraphStateException("Workflow routes sources mismatch the default topology, expected sources: "
                    + reference.keySet());
        }
        Set<String> nodeIds = nodeIds(reference);
        for (Map.Entry<String, Map<String, String>> entry : reference.entrySet()) {
            String source = entry.getKey();
            Map<String, String> branches = topology.get(source);
            if (branches == null || !branches.keySet().equals(entry.getValue().keySet())) {
                throw new GraphStateException("Workflow routes branch keys of node [" + source
                        + "] mismatch the default topology, expected branch keys: " + entry.getValue().keySet());
            }
            for (Map.Entry<String, String> branch : branches.entrySet()) {
                validateTarget(source, branch.getKey(), branch.getValue(), nodeIds);
            }
        }

        Set<String> reachable = reachableFromStart(topology);
        if (!reachable.containsAll(nodeIds)) {
            Set<String> unreachable = new LinkedHashSet<>(nodeIds);
            unreachable.removeAll(reachable);
            throw new GraphStateException("Workflow routes contain nodes not reachable from START: " + unreachable);
        }
        Set<String> reachingEnd = nodesReachingEnd(topology);
        if (!reachingEnd.containsAll(nodeIds)) {
            Set<String> deadEnds = new LinkedHashSet<>(nodeIds);
            deadEnds.removeAll(reachingEnd);
            throw new GraphStateException("Workflow routes contain nodes that cannot reach END: " + deadEnds);
        }
    }

    private static void validateTarget(String source, String branchKey, String target, Set<String> nodeIds)
            throws GraphStateException {
        if (target == null || target.isBlank()) {
            throw new GraphStateException(
                    "Workflow routes branch [" + branchKey + "] of node [" + source + "] has no target node");
        }
        if (START.equals(target)) {
            throw new GraphStateException(
                    "Workflow routes branch [" + branchKey + "] of node [" + source + "] must not target START");
        }
        if (!END.equals(target) && !nodeIds.contains(target)) {
            throw new GraphStateException("Workflow routes branch [" + branchKey + "] of node [" + source
                    + "] targets an unknown node [" + target + "], known nodes: " + nodeIds);
        }
    }

    /**
     * 提取拓扑中的全部节点 ID（不含 START 与 END）：既包含作为边的源出现的节点，也包含作为目标
     * 出现的节点，与 {@code DataAgentConfiguration#nl2sqlGraph} 注册的节点集合一致。
     *
     * @param topology 工作流拓扑
     * @return 有序的节点 ID 集合
     */
    private static Set<String> nodeIds(Map<String, Map<String, String>> topology) {
        Set<String> nodeIds = new LinkedHashSet<>();
        for (Map.Entry<String, Map<String, String>> entry : topology.entrySet()) {
            if (!START.equals(entry.getKey()) && !END.equals(entry.getKey())) {
                nodeIds.add(entry.getKey());
            }
            for (String target : entry.getValue().values()) {
                if (!START.equals(target) && !END.equals(target)) {
                    nodeIds.add(target);
                }
            }
        }
        return nodeIds;
    }

    /**
     * 计算从 START 出发沿路由表可达的节点集合。
     */
    private static Set<String> reachableFromStart(Map<String, Map<String, String>> topology) {
        Set<String> visited = new LinkedHashSet<>();
        Deque<String> pending = new ArrayDeque<>();
        pending.push(START);
        while (!pending.isEmpty()) {
            String current = pending.pop();
            if (!visited.add(current)) {
                continue;
            }
            Map<String, String> branches = topology.get(current);
            if (branches == null) {
                continue;
            }
            for (String target : branches.values()) {
                if (!END.equals(target) && !visited.contains(target)) {
                    pending.push(target);
                }
            }
        }
        visited.remove(START);
        return visited;
    }

    /**
     * 计算能沿路由表到达 END 的节点集合。
     */
    private static Set<String> nodesReachingEnd(Map<String, Map<String, String>> topology) {
        Map<String, Set<String>> predecessors = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, String>> entry : topology.entrySet()) {
            for (String target : entry.getValue().values()) {
                predecessors.computeIfAbsent(target, key -> new HashSet<>()).add(entry.getKey());
            }
        }

        Set<String> reaching = new LinkedHashSet<>();
        Deque<String> pending = new ArrayDeque<>();
        pending.push(END);
        while (!pending.isEmpty()) {
            String current = pending.pop();
            if (!reaching.add(current)) {
                continue;
            }
            for (String predecessor : predecessors.getOrDefault(current, Set.of())) {
                if (!reaching.contains(predecessor)) {
                    pending.push(predecessor);
                }
            }
        }
        reaching.remove(END);
        return reaching;
    }

    /**
     * 节点 ID 对应的既有节点类，与 {@code DataAgentConfiguration#nl2sqlGraph} 注册的节点一致。
     */
    private static Class<? extends NodeAction> nodeClass(String nodeId) {
        return switch (nodeId) {
            case INTENT_RECOGNITION_NODE -> IntentRecognitionNode.class;
            case EVIDENCE_RECALL_NODE -> EvidenceRecallNode.class;
            case QUERY_ENHANCE_NODE -> QueryEnhanceNode.class;
            case SCHEMA_RECALL_NODE -> SchemaRecallNode.class;
            case TABLE_RELATION_NODE -> TableRelationNode.class;
            case FEASIBILITY_ASSESSMENT_NODE -> FeasibilityAssessmentNode.class;
            case SQL_GENERATE_NODE -> SqlGenerateNode.class;
            case PLANNER_NODE -> PlannerNode.class;
            case PLAN_EXECUTOR_NODE -> PlanExecutorNode.class;
            case SQL_EXECUTE_NODE -> SqlExecuteNode.class;
            case PYTHON_GENERATE_NODE -> PythonGenerateNode.class;
            case PYTHON_EXECUTE_NODE -> PythonExecuteNode.class;
            case PYTHON_ANALYZE_NODE -> PythonAnalyzeNode.class;
            case REPORT_GENERATOR_NODE -> ReportGeneratorNode.class;
            case SEMANTIC_CONSISTENCY_NODE -> SemanticConsistencyNode.class;
            case HUMAN_FEEDBACK_NODE -> HumanFeedbackNode.class;
            default -> throw new IllegalStateException("Unknown workflow node id: " + nodeId);
        };
    }

    /**
     * 源节点对应的既有条件边分发器绑定，与 {@code DataAgentConfiguration#nl2sqlGraph} 一致：
     * SqlGenerateDispatcher 保持 Spring Bean 绑定，PythonExecutorDispatcher 复用代码执行器配置，
     * 其余分发器按原方式构建。
     */
    private static AsyncEdgeAction dispatcher(String source, NodeBeanUtil beans, CodeExecutorProperties props) {
        return switch (source) {
            case INTENT_RECOGNITION_NODE -> edge_async(new IntentRecognitionDispatcher());
            case QUERY_ENHANCE_NODE -> edge_async(new QueryEnhanceDispatcher());
            case SCHEMA_RECALL_NODE -> edge_async(new SchemaRecallDispatcher());
            case TABLE_RELATION_NODE -> edge_async(new TableRelationDispatcher());
            case FEASIBILITY_ASSESSMENT_NODE -> edge_async(new FeasibilityAssessmentDispatcher());
            case PYTHON_EXECUTE_NODE -> edge_async(new PythonExecutorDispatcher(props));
            case PLAN_EXECUTOR_NODE -> edge_async(new PlanExecutorDispatcher());
            case HUMAN_FEEDBACK_NODE -> edge_async(new HumanFeedbackDispatcher());
            case SQL_GENERATE_NODE -> beans.getEdgeBeanAsync(SqlGenerateDispatcher.class);
            case SEMANTIC_CONSISTENCY_NODE -> edge_async(new SemanticConsistenceDispatcher());
            case SQL_EXECUTE_NODE -> edge_async(new SQLExecutorDispatcher());
            default -> throw new IllegalStateException("Node [" + source + "] has no conditional edge dispatcher");
        };
    }

    /**
     * 构建仅含一条固定边的分支表。
     *
     * @param target 固定边的目标节点 ID
     * @return 以 {@link #FIXED_EDGE_KEY} 为键的分支表
     */
    private static Map<String, String> fixedEdge(String target) {
        Map<String, String> branches = new LinkedHashMap<>();
        branches.put(FIXED_EDGE_KEY, target);
        return branches;
    }

    /**
     * 构建条件边分支表：分支键为分发器返回值，默认目标与分支键一致。
     *
     * @param targets 分发器可能返回的全部目标节点 ID
     * @return 以各目标节点 ID 为键的分支表
     */
    private static Map<String, String> conditionalEdges(String... targets) {
        Map<String, String> branches = new LinkedHashMap<>();
        for (String target : targets) {
            branches.put(target, target);
        }
        return branches;
    }

}
