package com.xue.demo.advisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Component;

/**
 * 自定义 Advisor：记录请求内容、耗时和 Token 用量。
 * Advisor 是 Spring AI 的拦截器机制，聊天记忆、RAG 都是基于它实现的。
 */
@Component
public class LoggingAdvisor implements BaseAdvisor {

    private static final Logger log = LoggerFactory.getLogger(LoggingAdvisor.class);

    private static final String START_TIME = "demo.startTime";

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        log.info("[Advisor] 请求: {}", abbreviate(request.prompt().getContents(), 200));
        return request;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        Usage usage = response.chatResponse() == null
                ? null
                : response.chatResponse().getMetadata().getUsage();
        log.info("[Advisor] 完成，tokens={}", usage == null ? "-" : usage.getTotalTokens());
        return response;
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private String abbreviate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}