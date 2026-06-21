package com.kkhanna.pipeline.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kkhanna.pipeline.model.PipelineRule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Reads pipeline-rules.json from classpath and exposes a lookup map.
// Adding a new event type = add one entry to the JSON. No code changes.
@Configuration
public class PipelineRuleLoader {

    @Value("classpath:pipeline-rules.json")
    private Resource rulesFile;

    @Bean
    public Map<String, PipelineRule> pipelineRules(ObjectMapper objectMapper) throws IOException {
        List<PipelineRule> rules = objectMapper.readValue(
                rulesFile.getInputStream(),
                new TypeReference<>() {}
        );
        return rules.stream()
                .collect(Collectors.toMap(PipelineRule::getEventType, r -> r));
    }
}
