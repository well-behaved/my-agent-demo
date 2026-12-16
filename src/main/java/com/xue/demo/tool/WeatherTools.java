package com.xue.demo.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 工具示例：天气查询（演示用模拟数据）。
 */
@Component
public class WeatherTools {

    @Tool(description = "查询指定城市的当前天气，返回温度、天气状况和空气质量")
    public String currentWeather(
            @ToolParam(description = "城市名称，例如 北京、上海、广州") String city) {
        Map<String, String> weather = Map.of(
                "北京", "晴，18℃，空气质量良",
                "上海", "多云，22℃，空气质量优",
                "广州", "小雨，26℃，空气质量良",
                "深圳", "阴，25℃，空气质量良",
                "杭州", "多云，20℃，空气质量优");
        return weather.getOrDefault(city, city + " 当前：晴，20℃，空气质量良");
    }
}