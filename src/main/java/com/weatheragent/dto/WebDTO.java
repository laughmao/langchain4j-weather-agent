package com.weatheragent.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

public class WebDTO {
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
