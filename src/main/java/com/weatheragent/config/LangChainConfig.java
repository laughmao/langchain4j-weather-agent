package com.weatheragent.config;

import com.weatheragent.service.WeatherTool;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LangChain4j 配置类
 * 
 * 手动配置 LangChain4j 组件：
 * - ChatLanguageModel（聊天语言模型）
 * - WeatherTool（天气查询工具）
 */
@Configuration
public class LangChainConfig {

    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String apiKey;

    @Value("${langchain4j.open-ai.chat-model.base-url}")
    private String baseUrl;

    @Value("${langchain4j.open-ai.chat-model.model-name}")
    private String modelName;

    /**
     * 配置 ChatLanguageModel
     * 
     * 这是 LangChain4j 的核心组件，用于与 LLM 交互
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.7)
                .timeout(java.time.Duration.ofSeconds(30))
                .build();
    }

    /**
     * WeatherTool bean
     * 
     * LangChain4j 会自动扫描 @Tool 注解的方法
     */
    @Bean
    public WeatherTool weatherTool() {
        return new WeatherTool();
    }

    @Bean
    public MessageWindowChatMemory chatMemory() {
        return MessageWindowChatMemory.withMaxMessages(10);
    }
}
