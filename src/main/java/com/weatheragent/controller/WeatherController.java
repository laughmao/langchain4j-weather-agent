package com.weatheragent.controller;

import com.weatheragent.service.WeatherAgentService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 天气查询 REST 控制器
 * 
 * 提供 HTTP API 接口供外部调用
 * 演示了如何将 LangChain4j AI 服务集成到 Spring Boot REST API 中
 */
@Slf4j
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    // 注入 AI 服务
    private final WeatherAgentService weatherAgentService;

    /**
     * 根路径 - 返回 API 信息
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "LangChain4j Weather Agent API");
        response.put("version", "1.0.0");
        response.put("framework", "LangChain4j + Spring Boot");
        response.put("endpoints", Map.of(
                "POST /api/weather/query", "查询天气",
                "GET /api/weather/health", "健康检查"
        ));
        return ResponseEntity.ok(response);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("service", "Weather Agent Service");
        return ResponseEntity.ok(response);
    }

    /**
     * 查询天气
     * 
     * POST /api/weather/query
     * Body: {"question": "北京的天气怎么样？"}
     * 
     * @param request 查询请求
     * @return 查询结果
     */
    @PostMapping("/query")
    public ResponseEntity<QueryResponse> queryWeather(@RequestBody QueryRequest request) {
        log.info("📥 收到查询请求: {}", request.getQuestion());
        
        try {
            String answer = weatherAgentService.queryWeather(request.getQuestion());
            log.info("📤 返回查询结果");
            
            return ResponseEntity.ok(new QueryResponse(answer, request.getQuestion()));
            
        } catch (Exception e) {
            log.error("❌ 查询时出错", e);
            return ResponseEntity.internalServerError()
                    .body(new QueryResponse("❌ 查询失败: " + e.getMessage(), request.getQuestion()));
        }
    }

    /**
     * 简化的查询接口（GET 请求）
     * 
     * GET /api/weather/query?question=北京的天气
     * 
     * @param question 查询问题
     * @return 查询结果
     */
    @GetMapping("/query")
    public ResponseEntity<QueryResponse> queryWeatherSimple(@RequestParam String question) {
        return queryWeather(new QueryRequest(question));
    }

    /**
     * 聊天式查询（带记忆）
     * 
     * POST /api/weather/chat
     * Body: {"message": "北京今天天气如何？"}
     * 
     * 注意：需要在配置中注入带记忆的服务实例
     * 
     * @param request 聊天消息
     * @return AI 回复
     */
    @PostMapping("/chat")
    public ResponseEntity<QueryResponse> chat(@RequestBody ChatRequest request) {
        log.info("💬 收到聊天消息: {}", request.getMessage());
        
        try {
            // 注意：这里使用 queryWeatherWithMemory 方法
            // 需要在配置中正确注入 ChatMemory
            String answer = weatherAgentService.queryWeather(request.getMessage());
            
            return ResponseEntity.ok(new QueryResponse(answer, request.getMessage()));
            
        } catch (Exception e) {
            log.error("❌ 聊天时出错", e);
            return ResponseEntity.internalServerError()
                    .body(new QueryResponse("❌ 聊天失败: " + e.getMessage(), request.getMessage()));
        }
    }

    // ========== 请求/响应模型 ==========

    /**
     * 查询请求
     */
    @Data
    public static class QueryRequest {
        private String question;
        
        public QueryRequest() {}
        
        public QueryRequest(String question) {
            this.question = question;
        }
    }

    /**
     * 聊天请求
     */
    @Data
    public static class ChatRequest {
        private String message;
    }

    /**
     * 查询响应
     */
    @Data
    @RequiredArgsConstructor
    public static class QueryResponse {
        private final String answer;
        private final String question;
    }
}
