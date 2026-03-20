package com.weatheragent.service;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

/**
 * 天气查询工具
 * 
 * LangChain4j 的 Tool 注解功能：
 * - @Tool 注解标记一个方法为可被 Agent 调用的工具
 * - 方法参数会被自动解析为工具的输入参数
 * - 方法返回值会被传递给 Agent
 */
@Slf4j
public class WeatherTool {

    private final OkHttpClient httpClient = new OkHttpClient();

    /**
     * 查询当前天气
     * 
     * 参数说明：
     * - city: 城市名称（必需）
     * - unit: 温度单位（可选，默认摄氏度）
     * 
     * @param city 要查询天气的城市名称，例如：北京、上海、纽约
     * @param unit 温度单位：celsius（摄氏度）或 fahrenheit（华氏度），默认为 celsius
     * @return 天气信息字符串
     */
    @Tool("查询指定城市的当前天气信息，包括温度、天气状况、湿度和风速")
    public String queryWeather(String city, String unit) {
        log.info("🔍 查询天气: city={}, unit={}", city, unit);
        
        // 处理默认参数
        if (unit == null || unit.trim().isEmpty()) {
            unit = "celsius";
        }
        
        try {
            // 使用 wttr.in API 获取天气数据
            String url = "https://wttr.in/" + city + "?format=j1";
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            Response response = httpClient.newCall(request).execute();
            if (!response.isSuccessful()) {
                return "❌ 查询天气失败: HTTP " + response.code();
            }
            
            String responseBody = response.body().string();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            
            // 解析当前天气数据
            JsonArray currentConditions = json.getAsJsonArray("current_condition");
            if (currentConditions == null || currentConditions.size() == 0) {
                return "❌ 无法解析天气数据";
            }
            
            JsonObject current = currentConditions.get(0).getAsJsonObject();
            int tempC = current.get("temp_C").getAsInt();
            int tempF = current.get("temp_F").getAsInt();
            String humidity = current.get("humidity").getAsString();
            
            // 获取天气描述
            JsonArray weatherDescArray = current.getAsJsonArray("weatherDesc");
            String weatherDesc = "未知";
            if (weatherDescArray != null && weatherDescArray.size() > 0) {
                weatherDesc = weatherDescArray.get(0).getAsJsonObject()
                        .get("value").getAsString();
            }
            
            String windSpeed = current.get("windspeedKmph").getAsString();
            
            // 根据单位选择温度
            int temp;
            String unitStr;
            if ("fahrenheit".equalsIgnoreCase(unit)) {
                temp = tempF;
                unitStr = "°F";
            } else {
                temp = tempC;
                unitStr = "°C";
            }
            
            // 格式化返回结果
            return String.format("""
                    🌤️ %s 当前天气：
                    ━━━━━━━━━━━━━━━━━
                    📍 地点：%s
                    🌡️ 温度：%d%s
                    🌤️ 天气：%s
                    💧 湿度：%s%%
                    💨 风速：%s km/h
                    ━━━━━━━━━━━━━━━━━
                    """,
                    city, city, temp, unitStr, weatherDesc, humidity, windSpeed
            ).trim();
            
        } catch (Exception e) {
            log.error("查询天气时出错", e);
            return "❌ 查询天气时出错: " + e.getMessage();
        }
    }

    /**
     * 查询天气预报
     * 
     * @param city 要查询天气预报的城市名称
     * @param days 预报天数，1-3天，默认为3天
     * @return 天气预报信息
     */
    @Tool("查询指定城市未来几天的天气预报，包括日期、天气描述和温度范围")
    public String queryWeatherForecast(String city, Integer days) {
        log.info("🔍 查询天气预报: city={}, days={}", city, days);
        
        // 处理默认参数
        if (days == null || days < 1) {
            days = 3;
        }
        days = Math.min(days, 3); // 最多3天
        
        try {
            String url = "https://wttr.in/" + city + "?format=j1&days=" + days;
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            Response response = httpClient.newCall(request).execute();
            if (!response.isSuccessful()) {
                return "❌ 查询天气预报失败: HTTP " + response.code();
            }
            
            String responseBody = response.body().string();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            
            JsonArray weatherArray = json.getAsJsonArray("weather");
            if (weatherArray == null) {
                return "❌ 无法解析天气预报数据";
            }
            
            StringBuilder result = new StringBuilder();
            result.append(String.format("📅 %s 未来 %d 天天气预报：\n", city, days));
            result.append("━━━━━━━━━━━━━━━━━━\n");
            
            for (int i = 0; i < Math.min(days, weatherArray.size()); i++) {
                JsonObject day = weatherArray.get(i).getAsJsonObject();
                String date = day.get("date").getAsString();
                int maxTemp = day.get("maxtempC").getAsInt();
                int minTemp = day.get("mintempC").getAsInt();
                
                // 获取天气描述
                JsonArray hourly = day.getAsJsonArray("hourly");
                String weatherDesc = "未知";
                if (hourly != null && hourly.size() > 0) {
                    JsonArray descArray = hourly.get(0).getAsJsonObject()
                            .getAsJsonArray("weatherDesc");
                    if (descArray != null && descArray.size() > 0) {
                        weatherDesc = descArray.get(0).getAsJsonObject()
                                .get("value").getAsString();
                    }
                }
                
                result.append(String.format("\n📆 %s\n", date));
                result.append(String.format("  🌤️ %s\n", weatherDesc));
                result.append(String.format("  🌡️ %d°C ~ %d°C\n", minTemp, maxTemp));
            }
            
            return result.toString().trim();
            
        } catch (Exception e) {
            log.error("查询天气预报时出错", e);
            return "❌ 查询天气预报时出错: " + e.getMessage();
        }
    }
}
