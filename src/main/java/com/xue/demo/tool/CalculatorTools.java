package com.xue.demo.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * 工具示例：计算器。
 */
@Component
public class CalculatorTools {

    @Tool(description = "对两个数字执行四则运算")
    public String calculate(
            @ToolParam(description = "第一个操作数") double a,
            @ToolParam(description = "运算符：+ - * /") String operator,
            @ToolParam(description = "第二个操作数") double b) {
        return switch (operator) {
            case "+" -> "结果：" + (a + b);
            case "-" -> "结果：" + (a - b);
            case "*" -> "结果：" + (a * b);
            case "/" -> b == 0
                    ? "错误：除数不能为 0"
                    : "结果：" + (a / b);
            default -> "错误：不支持的运算符 '" + operator + "'，请使用 + - * /";
        };
    }
}