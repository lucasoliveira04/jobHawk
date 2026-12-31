package com.ijobhawk.jobhawk.config;

import com.ijobhawk.jobhawk.service.JobExtractor;
import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class LlmConfig {

    @Bean
    ChatModel chatModel(
            @Value("${jobhawk.llm.api-key}") String apiKey,
            @Value("${jobhawk.llm.base-url}") String baseUrl,
            @Value("${jobhawk.llm.model-name}") String modelName,
            @Value("${jobhawk.llm.temperature}") double temperature) {

        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(temperature)
                .supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean
    JobExtractor jobExtractor(ChatModel chatModel) {
        return AiServices.create(JobExtractor.class, chatModel);
    }

    @Bean
    PromptTemplate searchJobPromptTemplate(@Value("classpath:prompts/search-job.txt") Resource promptFile) throws IOException {
        return PromptTemplate.from(promptFile.getContentAsString(StandardCharsets.UTF_8));
    }
}
