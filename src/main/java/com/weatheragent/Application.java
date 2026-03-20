package com.weatheragent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 应用主类
 * 
 * 这是应用程序的入口点
 * 
 * LangChain4j 集成说明：
 * 1. 通过 langchain4j-spring-boot-starter 自动配置
 * 2. 自动扫描并注入 @AiService 标注的接口
 * 3. 自动注册标注了 @Tool 注解的方法
 * 4. 支持通过 application.properties 配置模型参数
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
