package com.xue.demo.demo;

import com.xue.demo.model.MovieRecommendation;
import com.xue.demo.rag.RagService;
import com.xue.demo.tool.CalculatorTools;
import com.xue.demo.tool.DateTimeTools;
import com.xue.demo.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 启动时自动演示各种能力（需设置 demo.runner.enabled=true）。
 * 每个演示独立 try/catch，某个调用失败不影响其它演示。
 */
@Component
@ConditionalOnProperty(prefix = "demo", name = "runner.enabled", havingValue = "true")
public class AiExamplesRunner implements ApplicationRunner {

    private final ChatClient chatClient;
    private final RagService ragService;
    private final QuestionAnswerAdvisor questionAnswerAdvisor;
    private final WeatherTools weatherTools;
    private final CalculatorTools calculatorTools;
    private final DateTimeTools dateTimeTools;

    public AiExamplesRunner(ChatClient chatClient,
                            RagService ragService,
                            QuestionAnswerAdvisor questionAnswerAdvisor,
                            WeatherTools weatherTools,
                            CalculatorTools calculatorTools,
                            DateTimeTools dateTimeTools) {
        this.chatClient = chatClient;
        this.ragService = ragService;
        this.questionAnswerAdvisor = questionAnswerAdvisor;
        this.weatherTools = weatherTools;
        this.calculatorTools = calculatorTools;
        this.dateTimeTools = dateTimeTools;
    }

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        section("1. 基础对话");
        try {
            String answer = chatClient.prompt()
                    .user("用一句话介绍 Spring AI。")
                    .call()
                    .content();
            System.out.println(answer);
        } catch (Exception e) {
            System.out.println("调用失败: " + e.getMessage());
        }

        section("2. 角色设定");
        try {
            String answer = chatClient.prompt()
                    .system("你是一名面试官，用中文提问。")
                    .user("我想面试 Java 后端岗位。")
                    .call()
                    .content();
            System.out.println(answer);
        } catch (Exception e) {
            System.out.println("调用失败: " + e.getMessage());
        }

        section("3. 结构化输出");
        try {
            MovieRecommendation movie = chatClient.prompt()
                    .system("只输出 JSON：title, year, genres, reason, rating")
                    .user("推荐一部科幻电影")
                    .call()
                    .entity(MovieRecommendation.class);
            System.out.println(movie);
        } catch (Exception e) {
            System.out.println("调用失败: " + e.getMessage());
        }

        section("4. 工具调用（Function Calling）");
        try {
            String answer = chatClient.prompt()
                    .user("北京现在天气怎么样？顺便算一下 123 * 456。")
                    .tools(weatherTools, calculatorTools)
                    .call()
                    .content();
            System.out.println(answer);
        } catch (Exception e) {
            System.out.println("调用失败（当前模型可能不支持工具调用）: " + e.getMessage());
        }

        section("5. 当前时间工具");
        try {
            String answer = chatClient.prompt()
                    .user("现在几点了？请用 Asia/Shanghai 时区。")
                    .tools(dateTimeTools)
                    .call()
                    .content();
            System.out.println(answer);
        } catch (Exception e) {
            System.out.println("调用失败（当前模型可能不支持工具调用）: " + e.getMessage());
        }

        section("6. RAG 知识库问答");
        try {
            String answer = chatClient.prompt()
                    .advisors(questionAnswerAdvisor)
                    .user("Spring AI 的聊天记忆是什么？")
                    .call()
                    .content();
            System.out.println(answer);
        } catch (Exception e) {
            System.out.println("调用失败: " + e.getMessage());
        }

        section("7. RAG 检索");
        ragService.search("Embedding 向量", 3).forEach(document ->
                System.out.printf("score=%s text=%s%n", document.getScore(), document.getText()));
    }

    private void section(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}