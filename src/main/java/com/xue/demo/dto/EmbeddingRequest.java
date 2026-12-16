package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record EmbeddingRequest(@NotBlank String text) {
}