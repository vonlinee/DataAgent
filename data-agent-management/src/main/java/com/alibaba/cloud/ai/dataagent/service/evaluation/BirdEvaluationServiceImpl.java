package com.alibaba.cloud.ai.dataagent.service.evaluation;

import com.alibaba.cloud.ai.dataagent.entity.evaluation.*;
import com.alibaba.cloud.ai.dataagent.evaluation.bird.BirdDatasetJsonlImporter;
import com.alibaba.cloud.ai.dataagent.mapper.evaluation.BirdEvaluationMapper;
import com.alibaba.cloud.ai.dataagent.agent.ReActDataAgentService;
import com.alibaba.cloud.ai.dataagent.dto.AgentRequest;
import com.alibaba.cloud.ai.dataagent.service.agent.AgentService;
import com.alibaba.cloud.ai.dataagent.service.datasource.DatasourceService;
import com.alibaba.cloud.ai.dataagent.evaluation.bird.BirdSqlPredictionExtractor;
import com.alibaba.cloud.ai.dataagent.evaluation.bird.BirdSqlEvaluator;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BirdEvaluationServiceImpl implements BirdEvaluationService {
    private final BirdEvaluationMapper mapper;
    private final ObjectMapper objectMapper;
    private final ReActDataAgentService reactService;
    private final AgentService agentService;
    private final DatasourceService datasourceService;
    private final EvaluationPlatformClient evaluationPlatformClient;
    public List<BirdDataset> datasets() { return mapper.datasets(); }
    public BirdDataset dataset(Long id) { return mapper.dataset(id); }
    public BirdDataset createDataset(BirdDataset d) { mapper.insertDataset(d); return d; }
    public BirdDataset importDataset(String name, String version, String split, InputStream input) throws IOException {
        BirdDataset d = new BirdDataset(); d.setName(name); d.setVersion(version); d.setSplit(split); mapper.insertDataset(d);
        List<BirdCase> items = new BirdDatasetJsonlImporter(objectMapper).read(input, d.getId());
        items.forEach(mapper::insertCase); mapper.updateDatasetCount(d.getId(), items.size()); d.setCaseCount(items.size()); return d;
    }
    public List<BirdCase> cases(Long id) { return mapper.cases(id); }
    public BirdCase addCase(BirdCase c) { mapper.insertCase(c); return c; }
    public List<BirdDatabaseBinding> bindings(Long id) { return mapper.bindings(id); }
    public BirdDatabaseBinding bind(BirdDatabaseBinding binding) {
        if (mapper.datasource(binding.getDatasourceId()) == null) throw new IllegalArgumentException("Datasource not found");
        BirdDatabaseBinding existing = mapper.binding(binding.getDatasetId(), binding.getDbId());
        if (existing == null) mapper.insertBinding(binding); else mapper.updateBinding(binding);
        return binding;
    }
    public List<BirdEvaluationJob> jobs() { return mapper.jobs(); }
    public BirdEvaluationJob createJob(BirdEvaluationJob j) { mapper.insertJob(j); return j; }
    public BirdEvaluationJob startJob(Long id) {
        BirdEvaluationJob job = mapper.job(id);
        if (job == null) throw new IllegalArgumentException("BIRD evaluation job not found: " + id);
        mapper.updateJobStatus(id, "QUEUED");
        java.util.concurrent.CompletableFuture.runAsync(() -> runJob(job));
        return mapper.job(id);
    }
    @Async("dbOperationExecutor")
    public void runJob(BirdEvaluationJob job) {
        List<BirdCase> items = mapper.cases(job.getDatasetId());
        BirdEvaluationRun run = new BirdEvaluationRun(); run.setJobId(job.getId()); run.setStatus("RUNNING"); run.setTotalCount(items.size()); mapper.insertRun(run);
        mapper.updateJobStatus(job.getId(), "RUNNING");
        int success = 0; int passed = 0; int failed = 0;
        for (BirdCase item : items) {
            BirdCaseRun caseRun = new BirdCaseRun(); caseRun.setRunId(run.getId()); caseRun.setCaseId(item.getId()); caseRun.setStatus("RUNNING");
            long started = System.nanoTime();
            try {
                Integer datasourceId = datasourceId(job.getDatasetId(), item.getDbId());
                AgentRequest request = AgentRequest.builder().agentId(job.getAgentId().toString())
                        .conversationId("bird-eval-" + run.getId() + "-" + item.getId())
                        .threadId(java.util.UUID.randomUUID().toString()).datasourceId(datasourceId).thinking(false)
                        .query(item.getQuestion() + (item.getEvidence() == null ? "" : "\\n\\nEvidence: " + item.getEvidence())).build();
                String answer = reactService.executeForEvaluation(request).block(java.time.Duration.ofSeconds(
                        job.getTimeoutSeconds() == null ? 180 : job.getTimeoutSeconds()));
                BirdSqlPredictionExtractor.ExtractionResult extraction = new BirdSqlPredictionExtractor().extract(answer);
                caseRun.setPredictedSql(extraction.sql());
                java.util.List<String> traceLines = com.alibaba.cloud.ai.dataagent.agent.EvaluationStreamEventHandler.takeTrace(request.getThreadId());
                caseRun.setTraceSummary(String.join(",", traceLines));
                if (extraction.sql() == null) { caseRun.setStatus("FAILED"); caseRun.setErrorType("SQL_NOT_FOUND"); caseRun.setErrorMessage(extraction.error()); failed++; }
                else {
                    BirdSqlEvaluator.Score score = new BirdSqlEvaluator().evaluate(datasourceService.getJdbcDatasource(datasourceId), extraction.sql(), item.getGoldSql());
                    caseRun.setExecutionCorrect(score.executionCorrect()); caseRun.setScore(score.executionCorrect() ? 1.0 : 0.0);
                    caseRun.setStatus(score.executionCorrect() ? "PASSED" : "FAILED"); caseRun.setErrorType(score.status());
                    if (score.executed()) success++; if (score.executionCorrect()) passed++; else failed++;
                }
            } catch (Exception ex) { caseRun.setStatus("FAILED"); caseRun.setErrorType("RUN_ERROR"); caseRun.setErrorMessage(ex.getMessage()); failed++; }
            caseRun.setLatencyMs(java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)); mapper.insertCaseRun(caseRun);
            if (caseRun.getId() != null) {
                int sequence = 0;
                for (String line : caseRun.getTraceSummary() == null ? java.util.List.<String>of() : java.util.List.of(caseRun.getTraceSummary().split(","))) {
                    String[] parts = line.split("\\|", 2); BirdCaseTrace trace = new BirdCaseTrace(); trace.setCaseRunId(caseRun.getId()); trace.setSequence(sequence++); trace.setEventType(parts.length > 1 ? parts[1] : line); mapper.insertTrace(trace);
                }
            }
        }
        run.setSuccessCount(success); run.setPassedCount(passed); run.setFailedCount(failed); run.setStatus(failed == 0 ? "COMPLETED" : success + passed > 0 ? "PARTIAL_FAILED" : "FAILED"); mapper.finishRun(run);
        mapper.finishJob(job.getId(), run.getStatus());
        evaluationPlatformClient.publishRun(run);
    }
    private Integer datasourceId(Long datasetId, String dbId) {
        BirdDatabaseBinding binding = mapper.binding(datasetId, dbId);
        if (binding != null) return binding.getDatasourceId();
        List<com.alibaba.cloud.ai.dataagent.entity.Datasource> all = datasourceService.getAllDatasource();
        return all.stream().filter(d -> dbId.equalsIgnoreCase(d.getName()) || dbId.equalsIgnoreCase(d.getDatabaseName()))
                .map(com.alibaba.cloud.ai.dataagent.entity.Datasource::getId).findFirst()
                .orElseThrow(() -> new IllegalStateException("No datasource is mapped to BIRD db_id " + dbId));
    }
    public List<BirdEvaluationRun> runs(Long id) { return mapper.runs(id); }
    public List<BirdCaseRun> caseRuns(Long id) { return mapper.caseRuns(id); }
    public List<BirdCaseTrace> traces(Long id) { return mapper.traces(id); }
}
