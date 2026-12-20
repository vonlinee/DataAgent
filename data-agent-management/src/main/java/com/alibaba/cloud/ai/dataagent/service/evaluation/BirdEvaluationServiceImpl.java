package com.alibaba.cloud.ai.dataagent.service.evaluation;

import com.alibaba.cloud.ai.dataagent.entity.evaluation.*;
import com.alibaba.cloud.ai.dataagent.evaluation.bird.BirdDatasetJsonlImporter;
import com.alibaba.cloud.ai.dataagent.mapper.evaluation.BirdEvaluationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BirdEvaluationServiceImpl implements BirdEvaluationService {
    private final BirdEvaluationMapper mapper;
    private final ObjectMapper objectMapper;
    public List<BirdDataset> datasets() { return mapper.datasets(); }
    public BirdDataset dataset(Long id) { return mapper.dataset(id); }
    public BirdDataset createDataset(BirdDataset d) { mapper.insertDataset(d); return d; }
    public BirdDataset importDataset(String name, String version, String split, InputStream input) throws IOException {
        BirdDataset d = new BirdDataset(); d.setName(name); d.setVersion(version); d.setSplit(split); mapper.insertDataset(d);
        List<BirdCase> items = new BirdDatasetJsonlImporter(objectMapper).read(input, d.getId());
        items.forEach(mapper::insertCase); return d;
    }
    public List<BirdCase> cases(Long id) { return mapper.cases(id); }
    public BirdCase addCase(BirdCase c) { mapper.insertCase(c); return c; }
    public List<BirdEvaluationJob> jobs() { return mapper.jobs(); }
    public BirdEvaluationJob createJob(BirdEvaluationJob j) { mapper.insertJob(j); return j; }
    public BirdEvaluationJob startJob(Long id) { mapper.updateJobStatus(id, "QUEUED"); return mapper.job(id); }
    public List<BirdEvaluationRun> runs(Long id) { return mapper.runs(id); }
    public List<BirdCaseRun> caseRuns(Long id) { return mapper.caseRuns(id); }
}
