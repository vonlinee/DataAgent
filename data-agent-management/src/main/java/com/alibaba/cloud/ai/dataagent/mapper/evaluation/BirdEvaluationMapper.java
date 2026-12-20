package com.alibaba.cloud.ai.dataagent.mapper.evaluation;
import com.alibaba.cloud.ai.dataagent.entity.evaluation.*; import org.apache.ibatis.annotations.*; import java.util.List;
@Mapper public interface BirdEvaluationMapper {
 @Select("SELECT * FROM bird_dataset ORDER BY create_time DESC") List<BirdDataset> datasets();
 @Select("SELECT * FROM bird_dataset WHERE id=#{id}") BirdDataset dataset(@Param("id") Long id);
 @Insert("INSERT INTO bird_dataset(name,description,version,split,case_count,status,create_time,update_time) VALUES(#{name},#{description},#{version},#{split},0,'READY',NOW(),NOW())") @Options(useGeneratedKeys=true,keyProperty="id") int insertDataset(BirdDataset d);
 @Select("SELECT * FROM bird_case WHERE dataset_id=#{id} AND enabled=1 ORDER BY case_index") List<BirdCase> cases(@Param("id") Long id);
 @Select("SELECT * FROM bird_case WHERE id=#{id}") BirdCase caseById(@Param("id") Long id);
 @Update("UPDATE bird_dataset SET case_count=#{count},update_time=NOW() WHERE id=#{id}") int updateDatasetCount(@Param("id") Long id,@Param("count") Integer count);
 @Select("SELECT * FROM datasource WHERE id=#{id}") com.alibaba.cloud.ai.dataagent.entity.Datasource datasource(@Param("id") Integer id);
 @Select("SELECT * FROM bird_database_binding WHERE dataset_id=#{datasetId} AND db_id=#{dbId}") BirdDatabaseBinding binding(@Param("datasetId") Long datasetId,@Param("dbId") String dbId);
 @Insert("INSERT INTO bird_database_binding(dataset_id,db_id,datasource_id,read_only) VALUES(#{datasetId},#{dbId},#{datasourceId},#{readOnly})") int insertBinding(BirdDatabaseBinding b);
 @Update("UPDATE bird_database_binding SET datasource_id=#{datasourceId},read_only=#{readOnly} WHERE dataset_id=#{datasetId} AND db_id=#{dbId}") int updateBinding(BirdDatabaseBinding b);
 @Select("SELECT * FROM bird_database_binding WHERE dataset_id=#{id} ORDER BY db_id") List<BirdDatabaseBinding> bindings(@Param("id") Long datasetId);
 @Insert("INSERT INTO bird_case(dataset_id,case_index,db_id,question,evidence,gold_sql,difficulty,metadata_json,enabled,create_time) VALUES(#{datasetId},#{caseIndex},#{dbId},#{question},#{evidence},#{goldSql},#{difficulty},#{metadataJson},#{enabled},NOW())") @Options(useGeneratedKeys=true,keyProperty="id") int insertCase(BirdCase c);
 @Select("SELECT * FROM bird_evaluation_job ORDER BY create_time DESC") List<BirdEvaluationJob> jobs();
 @Select("SELECT * FROM bird_evaluation_job WHERE id=#{id}") BirdEvaluationJob job(@Param("id") Long id);
 @Insert("INSERT INTO bird_evaluation_job(name,dataset_id,agent_id,concurrency,timeout_seconds,status,create_time,update_time) VALUES(#{name},#{datasetId},#{agentId},#{concurrency},#{timeoutSeconds},'CREATED',NOW(),NOW())") @Options(useGeneratedKeys=true,keyProperty="id") int insertJob(BirdEvaluationJob j);
 @Update("UPDATE bird_evaluation_job SET status=#{status},update_time=NOW() WHERE id=#{id}") int updateJobStatus(@Param("id") Long id,@Param("status") String status);
 @Insert("INSERT INTO bird_evaluation_run(job_id,status,total_count,success_count,passed_count,failed_count,started_at) VALUES(#{jobId},#{status},#{totalCount},0,0,0,NOW())") @Options(useGeneratedKeys=true,keyProperty="id") int insertRun(BirdEvaluationRun r);
 @Insert("INSERT INTO bird_case_run(run_id,case_id,status,predicted_sql,error_type,error_message,trace_summary,exact_match,execution_correct,score,latency_ms,started_at,finished_at) VALUES(#{runId},#{caseId},#{status},#{predictedSql},#{errorType},#{errorMessage},#{traceSummary},#{exactMatch},#{executionCorrect},#{score},#{latencyMs},NOW(),NOW())") @Options(useGeneratedKeys=true,keyProperty="id") int insertCaseRun(BirdCaseRun r);
 @Update("UPDATE bird_evaluation_run SET status=#{status},success_count=#{successCount},passed_count=#{passedCount},failed_count=#{failedCount},finished_at=NOW() WHERE id=#{id}") int finishRun(BirdEvaluationRun r);
 @Update("UPDATE bird_evaluation_job SET status=#{status},update_time=NOW() WHERE id=#{id}") int finishJob(@Param("id") Long id,@Param("status") String status);
 @Select("SELECT * FROM bird_evaluation_run WHERE job_id=#{id} ORDER BY id DESC") List<BirdEvaluationRun> runs(@Param("id") Long id);
 @Select("SELECT * FROM bird_case_run WHERE run_id=#{id} ORDER BY id") List<BirdCaseRun> caseRuns(@Param("id") Long id);
 @Insert("INSERT INTO bird_case_trace(case_run_id,sequence,event_type,text,create_time) VALUES(#{caseRunId},#{sequence},#{eventType},#{text},NOW())") int insertTrace(BirdCaseTrace trace);
 @Select("SELECT * FROM bird_case_trace WHERE case_run_id=#{id} ORDER BY sequence") List<BirdCaseTrace> traces(@Param("id") Long id);
}
