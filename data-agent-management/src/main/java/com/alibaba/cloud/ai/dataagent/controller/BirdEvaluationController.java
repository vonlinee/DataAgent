package com.alibaba.cloud.ai.dataagent.controller;
import com.alibaba.cloud.ai.dataagent.entity.evaluation.*;
import com.alibaba.cloud.ai.dataagent.service.evaluation.BirdEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
@RestController @RequestMapping("/api/evaluations/bird") @RequiredArgsConstructor
public class BirdEvaluationController {
 private final BirdEvaluationService service;
 @GetMapping("/datasets") public List<BirdDataset> datasets(){return service.datasets();}
 @GetMapping("/datasets/{id}") public BirdDataset dataset(@PathVariable Long id){return service.dataset(id);}
 @PostMapping("/datasets") public BirdDataset createDataset(@RequestBody BirdDataset d){return service.createDataset(d);}
 @PostMapping("/datasets/import") public BirdDataset importDataset(@RequestParam String name,@RequestParam(required=false) String version,@RequestParam(required=false) String split,@RequestParam("file") MultipartFile file) throws IOException {return service.importDataset(name,version,split,file.getInputStream());}
 @GetMapping("/datasets/{id}/cases") public List<BirdCase> cases(@PathVariable Long id){return service.cases(id);}
 @PostMapping("/cases") public BirdCase addCase(@RequestBody BirdCase c){return service.addCase(c);}
 @GetMapping("/datasets/{id}/bindings") public List<BirdDatabaseBinding> bindings(@PathVariable Long id){return service.bindings(id);}
 @PutMapping("/datasets/{id}/bindings") public BirdDatabaseBinding bind(@PathVariable Long id,@RequestBody BirdDatabaseBinding b){b.setDatasetId(id);return service.bind(b);}
 @GetMapping("/jobs") public List<BirdEvaluationJob> jobs(){return service.jobs();}
 @PostMapping("/jobs") public BirdEvaluationJob createJob(@RequestBody BirdEvaluationJob j){return service.createJob(j);}
 @PostMapping("/jobs/{id}/start") public BirdEvaluationJob start(@PathVariable Long id){return service.startJob(id);}
 @GetMapping("/jobs/{id}/runs") public List<BirdEvaluationRun> runs(@PathVariable Long id){return service.runs(id);}
 @GetMapping("/runs/{id}/cases") public List<BirdCaseRun> caseRuns(@PathVariable Long id){return service.caseRuns(id);}
 @GetMapping("/case-runs/{id}/trace") public List<BirdCaseTrace> traces(@PathVariable Long id){return service.traces(id);}
}
