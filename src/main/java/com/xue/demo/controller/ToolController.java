package com.xue.demo.controller;

import com.xue.demo.dto.PromptRequest;
import jakarta.validation.Valid;
import com.xue.demo.tool.CalculatorTools;
import com.xue.demo.tool.DateTimeTools;
import com.xue.demo.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Function Calling 示例：让模型调用本地工具。
 */
@RestController
@RequestMapping("/api/tools")
public class ToolController {

    private final ChatClient chatClient;
    private final WeatherTools weatherTools;
    private final CalculatorTools calculatorTools;
    private final DateTimeTools dateTimeTools;

    public ToolController(ChatClient chatClient,
                          WeatherTools weatherTools,
                          CalculatorTools calculatorTools,
                          DateTimeTools dateTimeTools) {
        this.chatClient = chatClient;
        this.weatherTools = weatherTools;
        this.calculatorTools = calculatorTools;
        this.dateTimeTools = dateTimeTools;
    }

    @PostMapping("/weather")
    public String weather(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .tools(weatherTools)
                .call()
                .content();
    }

    @PostMapping("/calc")
    public String calc(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .tools(calculatorTools)
                .call()
                .content();
    }

    @PostMapping("/time")
    public String time(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .tools(dateTimeTools)
                .call()
                .content();
    }

    /** 一次挂载多个工具，由模型自行决定调用哪一个 */
    @PostMapping("/auto")
    public String auto(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .tools(weatherTools, calculatorTools, dateTimeTools)
                .call()
                .content();
    }
}