package com.weatheragent.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.SystemMessage;

/**
 * LangChain4j AI 服务接口
 * 
 * @AiService 注解说明：
 * - 这是 LangChain4j 的核心功能之一
 * - LangChain4j 会自动实现这个接口，创建一个智能体
 * - 接口方法会被转换为与 LLM 的交互
 * - 方法参数会被注入到系统提示词中
 * 
 * 功能演示：
 * - 如何定义 AI 服务接口
 * - 如何集成自定义工具
 * - 如何配置系统消息
 */
@AiService
public interface WeatherAgentService {

    /**
     * 查询天气
     * 
     * LangChain4j 的工作流程：
     * 1. 用户将输入传递给这个方法
     * 2. LangChain4j 构建完整提示词（系统消息 + 用户输入）
     * 3. 调用 LLM API
     * 4. 如果需要，自动调用标注了 @Tool 的方法
     * 5. 返回最终结果
     * 
     * 系统消息说明：
     * - 这里定义了 AI 的角色和行为
     * - 告诉 AI 它可以做什么
     * - 指导 AI 如何与工具交互
     * - 定义回答的风格和格式
     * 
     * @param question 用户的天气查询问题
     * @return AI 的回答
     */
    @SystemMessage("""
            你是一个专业的天气查询助手。你的任务是帮助用户查询各个城市的天气信息。
            
            你有以下工具可以使用：
            1. weatherQuery - 查询城市的当前天气，包括温度、天气状况、湿度和风速
            2. weatherForecast - 查询城市未来几天的天气预报
            
            请根据用户的问题：
            1. 理解用户的意图（查询当前天气还是天气预报）
            2. 提取城市名称
            3. 选择合适的工具调用
            4. 用自然语言友好的方式回答用户
            
            回答时请注意：
            - 使用表情符号让回答更生动
            - 保持回答简洁明了
            - 如果无法识别城市，请询问用户
            """)
    String queryWeather(String question);

    /**
     * 带记忆的天气查询
     * 
     * 这个方法演示了 LangChain4j 的会话记忆功能
     * 通过注入 ChatMemory（需要在配置类中配置），
     * Agent 可以记住之前的对话上下文
     * 
     * @param question 用户的天气查询问题
     * @return AI 的回答
     */
    @SystemMessage("""
            你是一个专业的天气查询助手。你可以帮助用户查询各个城市的当前天气和天气预报。
            
            你有记忆能力，可以记住用户之前的问题和上下文。
            如果用户问"那呢"、"呢"等指代性词语，请根据上下文理解用户意图。
            """)
    String queryWeatherWithMemory(String question);
}
