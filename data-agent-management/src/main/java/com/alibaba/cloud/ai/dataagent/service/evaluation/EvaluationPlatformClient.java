package com.alibaba.cloud.ai.dataagent.service.evaluation;

import com.alibaba.cloud.ai.dataagent.entity.evaluation.BirdEvaluationRun;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/** Adapter for an external evaluation platform. Disabled when no endpoint is configured. */
@Slf4j
@Component
public class EvaluationPlatformClient {
    private final WebClient client;
    private final String endpoint;

    public EvaluationPlatformClient(WebClient.Builder builder,
            @Value("${data-agent.evaluation.platform.endpoint:}") String endpoint) {
        this.endpoint = endpoint == null ? "" : endpoint.trim();
        this.client = builder.build();
    }

    public void publishRun(BirdEvaluationRun run) {
        if (endpoint.isBlank()) return;
        client.post().uri(endpoint).bodyValue(run).retrieve().toBodilessEntity()
                .doOnError(error -> log.warn("Evaluation platform publish failed for run {}", run.getId(), error))
                .subscribe();
    }
}
