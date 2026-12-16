package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record TemplateRequest(@NotBlank String topic,
                              @NotBlank String language,
                              String style) {
}