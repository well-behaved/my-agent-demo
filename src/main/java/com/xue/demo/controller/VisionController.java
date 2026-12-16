package com.xue.demo.controller;

import com.xue.demo.config.DemoProperties;
import com.xue.demo.dto.VisionRequest;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * 多模态示例：图片理解。
 * 注意：需要模型支持图片输入（如 GPT-4o、通义视觉），默认 demo.vision.enabled=false。
 */
@RestController
@RequestMapping("/api/vision")
public class VisionController {

    private final ChatClient chatClient;
    private final DemoProperties properties;

    public VisionController(ChatClient chatClient, DemoProperties properties) {
        this.chatClient = chatClient;
        this.properties = properties;
    }

    @PostMapping("/describe")
    public String describe(@Valid @RequestBody VisionRequest request) {
        if (!properties.getVision().isEnabled()) {
            return "当前未开启图片理解：请在 application.yml 设置 demo.vision.enabled=true，"
                    + "并使用支持视觉的模型（如 gpt-4o、qwen-vl-max）后重试。";
        }
        UserMessage userMessage = UserMessage.builder()
                .text(request.prompt())
                .media(new Media(MediaType.IMAGE_JPEG, URI.create(request.imageUrl())))
                .build();
        return chatClient.prompt()
                .messages(userMessage)
                .call()
                .content();
    }
}