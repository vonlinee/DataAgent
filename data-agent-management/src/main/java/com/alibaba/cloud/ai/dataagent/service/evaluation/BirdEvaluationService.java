package com.alibaba.cloud.ai.dataagent.service.evaluation;
import com.alibaba.cloud.ai.dataagent.entity.evaluation.*; import java.util.List;
public interface BirdEvaluationService { List<BirdDataset> datasets(); BirdDataset dataset(Long id); BirdDataset createDataset(BirdDataset d); List<BirdCase> cases(Long id); BirdCase addCase(BirdCase c); List<BirdEvaluationJob> jobs(); BirdEvaluationJob createJob(BirdEvaluationJob j); BirdEvaluationJob startJob(Long id); List<BirdEvaluationRun> runs(Long id); }
