# 🌤️ LangChain4j Weather Agent

一个基于 **Java + LangChain4j + Spring Boot** 的智能天气查询 Agent，展示了 LangChain4j 的核心功能和最佳实践。

> **LangChain4j** 是 LangChain 的 Java 版本实现，为 Java 开发者提供了构建 LLM 应用的强大框架。

## 📚 学习重点

通过这个项目，你将学习到：

### 1. **LangChain4j 核心概念**
- **Tools（工具）**：使用 `@Tool` 注解创建可被 Agent 调用的工具
- **AiServices（AI 服务）**：使用 `@AiService` 注解创建智能服务接口
- **ChatLanguageModel**：LLM 模型配置和集成
- **ChatMemory（会话记忆）**：保持对话上下文
- **AiServices 构建器**：手动配置和组装 AI 服务

### 2. **Spring Boot 集成**
- LangChain4j Spring Boot Starter 自动配置
- REST API 控制器
- 依赖注入
- 配置文件管理

### 3. **项目结构**

```
langchain4j-weather-agent/
├── pom.xml                                    # Maven 配置
├── src/
│   └── main/
│       ├── java/com/weatheragent/
│       │   ├── Application.java                # Spring Boot 主类
│       │   ├── config/
│       │   │   └── LangChainConfig.java        # LangChain4j 配置
│       │   ├── controller/
│       │   │   └── WeatherController.java      # REST 控制器
│       │   └── service/
│       │       ├── WeatherAgentService.java    # AI 服务接口
│       │       └── WeatherTool.java            # 天气查询工具
│       └── resources/
│           └── application.properties          # 配置文件
└── README.md
```

## 🚀 快速开始

### 1. 配置 API Key

编辑 `src/main/resources/application.properties`，修改 API 配置：

```properties
# OpenAI API
langchain4j.open-ai.chat-model.api-key=your_real_api_key_here
langchain4j.open-ai.chat-model.base-url=https://api.openai.com/v1
langchain4j.open-ai.chat-model.model-name=gpt-4o-mini

# 或者使用通义千问
# langchain4j.open-ai.chat-model.base-url=https://dashscope.aliyuncs.com/compatible-mode/v1
# langchain4j.open-ai.chat-model.model-name=qwen-plus

# 或者使用 DeepSeek
# langchain4j.open-ai.chat-model.base-url=https://api.deepseek.com/v1
# langchain4j.open-ai.chat-model.model-name=deepseek-chat
```

### 2. 编译项目

```bash
cd /root/.openclaw/workspace/langchain4j-weather-agent
mvn clean compile
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn package
java -jar target/langchain4j-weather-agent-1.0.0.jar
```

启动成功后，访问：http://localhost:8080/api/weather/

## 📖 API 接口

### 1. 查询天气（POST）

**请求：**
```bash
curl -X POST http://localhost:8080/api/weather/query \
  -H "Content-Type: application/json" \
  -d '{"question": "北京的天气怎么样？"}'
```

**响应：**
```json
{
  "answer": "🌤️ 北京 当前天气：\n📍 地点：北京\n🌡️ 温度：25°C...",
  "question": "北京的天气怎么样？"
}
```

### 2. 查询天气（GET - 简化版）

```bash
curl "http://localhost:8080/api/weather/query?question=上海的天气"
```

### 3. 聊天接口（带记忆）

```bash
curl -X POST http://localhost:8080/api/weather/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "北京今天天气如何？"}'
```

### 4. 健康检查

```bash
curl http://localhost:8080/api/weather/health
```

## 💡 核心代码详解

### 1. 自定义工具（WeatherTool.java）

```java
@Tool(
    name = "weatherQuery",
    description = "查询指定城市的当前天气信息"
)
public String queryWeather(String city, String unit) {
    // 实现天气查询逻辑
    // 返回格式化的天气信息
}
```

**关键点：**
- `@Tool` 注解标记方法为工具
- `name`：工具唯一标识
- `description`：Agent 根据此描述选择工具
- 方法参数自动转换为工具输入
- 返回值传递给 Agent

### 2. AI 服务接口（WeatherAgentService.java）

```java
@AiService
public interface WeatherAgentService {
    
    @SystemMessage("""
        你是一个专业的天气查询助手。
        你有以下工具可以使用：
        1. weatherQuery - 查询当前天气
        2. weatherForecast - 查询天气预报
        """)
    String queryWeather(String question);
}
```

**关键点：**
- `@AiService`：LangChain4j 自动实现此接口
- `@SystemMessage`：定义系统提示词
- 方法参数：用户输入
- 返回值：AI 的回复

### 3. 配置类（LangChainConfig.java）

```java
@Bean
public ChatLanguageModel chatLanguageModel(...) {
    return OpenAiChatModel.builder()
            .apiKey(apiKey)
            .baseUrl(baseUrl)
            .modelName(modelName)
            .temperature(0.7)
            .build();
}

@Bean
public MessageWindowChatMemory chatMemory() {
    return MessageWindowChatMemory.withMaxMessages(10);
}
```

**关键点：**
- 手动配置各个组件（LLM、Memory、Tools）
- 使用 `AiServices.builder()` 组装服务
- 注入到 Spring 容器

### 4. REST 控制器（WeatherController.java）

```java
@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    
    private final WeatherAgentService weatherAgentService;
    
    @PostMapping("/query")
    public ResponseEntity<QueryResponse> queryWeather(
            @RequestBody QueryRequest request) {
        String answer = weatherAgentService.queryWeather(request.getQuestion());
        return ResponseEntity.ok(new QueryResponse(answer, request.getQuestion()));
    }
}
```

## 🎓 学习建议

### 第一步：运行项目

```bash
mvn spring-boot:run
```

访问 http://localhost:8080/api/weather/ 查看服务状态。

### 第二步：测试 API

使用 curl 测试查询接口：

```bash
# 查询当前天气
curl -X POST http://localhost:8080/api/weather/query \
  -H "Content-Type: application/json" \
  -d '{"question": "北京的天气怎么样？"}'

# 查询天气预报
curl -X POST http://localhost:8080/api/weather/query \
  -H "Content-Type: application/json" \
  -d '{"question": "上海未来3天的天气预报"}'
```

### 第三步：阅读源码

按顺序阅读：
1. `WeatherTool.java` - 理解如何创建工具
2. `WeatherAgentService.java` - 理解 AI 服务接口
3. `LangChainConfig.java` - 理解配置和组件组装
4. `WeatherController.java` - 理解 REST 集成

### 第四步：添加新工具

尝试添加一个新工具，例如：

```java
@Tool(name = "getTime", description = "获取当前时间")
public String getCurrentTime() {
    return LocalDateTime.now().toString();
}
```

### 第五步：修改提示词

修改 `WeatherAgentService` 中的 `@SystemMessage`，观察行为变化。

## 🔧 LangChain4j 核心功能演示

| 功能 | 代码位置 |
|------|----------|
| @Tool 注解 | `WeatherTool.java:queryWeather` |
| @AiService 注解 | `WeatherAgentService.java` |
| @SystemMessage | `WeatherAgentService.java:queryWeather` |
| ChatLanguageModel | `LangChainConfig.java:chatLanguageModel` |
| ChatMemory | `LangChainConfig.java:chatMemory` |
| AiServices 构建器 | `LangChainConfig.java:weatherAgentServiceWithMemory` |
| OpenAiChatModel | `LangChainConfig.java:30` |
| MessageWindowChatMemory | `LangChainConfig.java:50` |

## 🆚 LangChain vs LangChain4j 对比

| 特性 | LangChain (Python) | LangChain4j (Java) |
|------|-------------------|---------------------|
| 语言 | Python | Java |
| 类型系统 | 动态类型 | 静态类型（强类型） |
| 工具定义 | 继承 `BaseTool` 类 | `@Tool` 注解 |
| AI 服务 | `AgentExecutor` | `@AiService` 注解 |
| 记忆管理 | `ConversationBufferMemory` | `MessageWindowChatMemory` |
| 配置方式 | Python 代码 | Spring Boot / Java Config |
| 适用场景 | 快速原型、数据科学 | 企业级应用、微服务 |

## 📚 参考资源

- [LangChain4j 官方文档](https://docs.langchain4j.dev/)
- [LangChain4j GitHub](https://github.com/langchain4j/langchain4j)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)

## 🔍 常见问题

**Q: 提示 API Key 错误**

A: 检查 `application.properties` 中的 `api-key` 配置。

**Q: Agent 无法正确调用工具**

A: 检查 `@Tool` 的 `description` 是否清晰明确。

**Q: 如何使用其他 LLM（如 Claude、通义千问）**

A: 修改 `base-url` 和 `model-name` 配置。

**Q: 如何部署到生产环境**

A: 打包成 JAR，使用 Docker 容器化，配置外部化配置。

## 🤝 扩展建议

1. **添加更多工具**：空气质量、紫外线指数、历史天气
2. **添加持久化记忆**：使用数据库存储对话历史
3. **添加认证**：API Key、JWT 认证
4. **添加 RAG**：集成向量数据库实现智能建议
5. **添加监控**：使用 Micrometer + Prometheus

## 📄 许可

MIT License

---

🎉 祝你学习愉快！
